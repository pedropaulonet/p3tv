package com.pedroso.museiptv;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.ArrayList;

import javax.net.ssl.SSLException;

/**
 * Tela do player em tela cheia.
 * Controle remoto: ↑ / ↓ troca de canal, ← / → ajusta/preenche o vídeo
 * (padrão: ajustado, sem cortar), OK pausa/retoma, Menu timer para
 * desligar, Guia abre a programação, Voltar volta à lista.
 * O nome do canal e as dicas somem sozinhos após 4 segundos.
 * Se o canal cair, reconecta sozinho algumas vezes e, se não der,
 * explica o motivo provável.
 */
public class PlayerActivity extends Activity {

    private static final int MAX_RETRIES = 5;
    private static final long OVERLAY_MS = 4000;

    private FitVideoView videoView;
    private String lang = "pt";
    private ProgressBar loadingBar;
    private TextView channelNameText;
    private TextView errorText;
    private TextView hintText;

    private ArrayList<String> urls;
    private ArrayList<String> names;
    private ArrayList<String> tvgIds;
    private ArrayList<String> countries;
    private ArrayList<String> epgUrls;
    private int pos = 0;
    private boolean paused = false;
    private int retries = 0;
    private boolean prepared = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hideOverlay = new Runnable() {
        @Override
        public void run() {
            if (!paused && errorText.getVisibility() != View.VISIBLE) {
                channelNameText.setVisibility(View.GONE);
                hintText.setVisibility(View.GONE);
            }
        }
    };
    private final Runnable watchdog = new Runnable() {
        @Override
        public void run() {
            // Carregando há tempo demais sem preparar: trata como queda.
            if (!prepared && !paused) {
                onStreamFailed(MediaPlayer.MEDIA_ERROR_TIMED_OUT, 0);
            }
        }
    };

    // Timer para desligar: 0 = desligado; Menu alterna 15/30/60/90 min.
    private static final int[] SLEEP_OPTIONS = {0, 15, 30, 60, 90};
    private int sleepIndex = 0;
    private final Runnable sleepRunnable = new Runnable() {
        @Override
        public void run() {
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        lang = I18n.lang(this);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        videoView = findViewById(R.id.video_view);
        loadingBar = findViewById(R.id.loading_bar);
        channelNameText = findViewById(R.id.channel_name);
        errorText = findViewById(R.id.error_text);
        hintText = findViewById(R.id.hint_text);

        urls = getIntent().getStringArrayListExtra("urls");
        names = getIntent().getStringArrayListExtra("names");
        tvgIds = getIntent().getStringArrayListExtra("tvg_ids");
        countries = getIntent().getStringArrayListExtra("countries");
        epgUrls = getIntent().getStringArrayListExtra("epg_urls");
        pos = getIntent().getIntExtra("pos", 0);
        if (urls == null || urls.isEmpty()) {
            finish();
            return;
        }
        if (pos < 0) pos = 0;
        if (pos >= urls.size()) pos = urls.size() - 1;

        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                prepared = true;
                retries = 0;
                handler.removeCallbacks(watchdog);
                // Ajusta o quadro inteiro na tela, sem cortar as bordas.
                videoView.setVideoSize(mp.getVideoWidth(), mp.getVideoHeight());
                loadingBar.setVisibility(View.GONE);
                errorText.setVisibility(View.GONE);
                channelNameText.setText(currentName());
                showOverlay();
                if (!paused) videoView.start();
            }
        });

        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                onStreamFailed(what, extra);
                return true; // erro tratado: não mostra o diálogo padrão
            }
        });

        videoView.setOnInfoListener(new MediaPlayer.OnInfoListener() {
            @Override
            public boolean onInfo(MediaPlayer mp, int what, int extra) {
                if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) {
                    loadingBar.setVisibility(View.VISIBLE);
                } else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END) {
                    loadingBar.setVisibility(View.GONE);
                }
                return false;
            }
        });

        playChannel(pos);
    }

    /** Mostra nome do canal + dicas e agenda para sumirem em 4 segundos. */
    private void showOverlay() {
        channelNameText.setVisibility(View.VISIBLE);
        hintText.setText(I18n.t(lang, "player_hint"));
        hintText.setVisibility(View.VISIBLE);
        handler.removeCallbacks(hideOverlay);
        handler.postDelayed(hideOverlay, OVERLAY_MS);
    }

    private void playChannel(int index) {
        pos = index;
        paused = false;
        prepared = false;
        retries = 0;
        channelNameText.setText(currentName());
        errorText.setVisibility(View.GONE);
        loadingBar.setVisibility(View.VISIBLE);
        showOverlay();
        startStream();
    }

    private void startStream() {
        prepared = false;
        handler.removeCallbacks(watchdog);
        handler.postDelayed(watchdog, 25000);
        videoView.stopPlayback();
        videoView.setVideoURI(Uri.parse(urls.get(pos)));
        videoView.requestFocus();
    }

    /** Canal caiu: tenta reconectar com espera crescente; no fim, explica. */
    private void onStreamFailed(final int what, final int extra) {
        handler.removeCallbacks(watchdog);
        if (paused) return;
        if (retries < MAX_RETRIES) {
            retries++;
            final int attempt = retries;
            loadingBar.setVisibility(View.VISIBLE);
            errorText.setVisibility(View.VISIBLE);
            errorText.setText(currentName() + "\n"
                    + String.format(I18n.t(lang, "reconnecting"), attempt, MAX_RETRIES));
            long delay = Math.min(2000L * attempt, 10000L);
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!paused) startStream();
                }
            }, delay);
            return;
        }
        // Não reconectou: descobre o motivo provável e mostra na tela.
        loadingBar.setVisibility(View.VISIBLE);
        errorText.setVisibility(View.VISIBLE);
        errorText.setText(currentName() + "\n" + I18n.t(lang, "guide_loading"));
        final String url = urls.get(pos);
        new Thread(new Runnable() {
            @Override
            public void run() {
                final String reason = explainFailure(url, what, extra);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        loadingBar.setVisibility(View.GONE);
                        errorText.setVisibility(View.VISIBLE);
                        errorText.setText(currentName() + "\n"
                                + I18n.t(lang, "unavailable") + "\n\n" + reason);
                        channelNameText.setVisibility(View.VISIBLE);
                        hintText.setVisibility(View.GONE);
                    }
                });
            }
        }).start();
    }

    /** Testa o endereço do canal para explicar por que não abriu. */
    private String explainFailure(String address, int what, int extra) {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo net = cm == null ? null : cm.getActiveNetworkInfo();
            if (net == null || !net.isConnected()) {
                return I18n.t(lang, "err_offline");
            }
        } catch (Exception ignored) {
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(address).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "p3TV/3.3");
            conn.setRequestProperty("Range", "bytes=0-1023");
            int code = conn.getResponseCode();
            if (code == 401 || code == 403) {
                return String.format(I18n.t(lang, "err_http"), code);
            }
            if (code == 404 || code == 410) {
                return String.format(I18n.t(lang, "err_gone"), code);
            }
            if (code >= 400) {
                return String.format(I18n.t(lang, "err_http"), code);
            }
            // Servidor respondeu: o problema é o formato/codec do vídeo.
            return I18n.t(lang, "err_format");
        } catch (UnknownHostException e) {
            return I18n.t(lang, "err_dns");
        } catch (SocketTimeoutException e) {
            return I18n.t(lang, "err_timeout");
        } catch (SSLException e) {
            return I18n.t(lang, "err_ssl");
        } catch (Exception e) {
            if (what == MediaPlayer.MEDIA_ERROR_TIMED_OUT) {
                return I18n.t(lang, "err_timeout");
            }
            return I18n.t(lang, "err_unknown");
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private void nextChannel() {
        if (urls == null || urls.isEmpty()) return;
        playChannel((pos + 1) % urls.size());
    }

    private void prevChannel() {
        if (urls == null || urls.isEmpty()) return;
        playChannel((pos - 1 + urls.size()) % urls.size());
    }

    private void togglePause() {
        if (videoView.isPlaying()) {
            videoView.pause();
            paused = true;
            channelNameText.setText(currentName() + "  —  " + I18n.t(lang, "paused"));
            channelNameText.setVisibility(View.VISIBLE);
            hintText.setVisibility(View.VISIBLE);
            handler.removeCallbacks(hideOverlay);
        } else {
            videoView.start();
            paused = false;
            channelNameText.setText(currentName());
            showOverlay();
        }
    }

    private void cycleSleepTimer() {
        sleepIndex = (sleepIndex + 1) % SLEEP_OPTIONS.length;
        handler.removeCallbacks(sleepRunnable);
        int minutes = SLEEP_OPTIONS[sleepIndex];
        if (minutes == 0) {
            Toast.makeText(this, I18n.t(lang, "sleep_off"), Toast.LENGTH_SHORT).show();
        } else {
            handler.postDelayed(sleepRunnable, minutes * 60L * 1000L);
            Toast.makeText(this, String.format(I18n.t(lang, "sleep_set"), minutes),
                    Toast.LENGTH_LONG).show();
        }
        showOverlay();
    }

    private void openGuide() {
        Intent intent = new Intent(this, GuideActivity.class);
        intent.putExtra("name", currentName());
        intent.putExtra("tvg_id", tvgIds != null && pos < tvgIds.size() ? tvgIds.get(pos) : "");
        intent.putExtra("country", countries != null && pos < countries.size()
                ? countries.get(pos) : "");
        intent.putStringArrayListExtra("epg_urls", epgUrls);
        startActivity(intent);
    }

    private String currentName() {
        return (names != null && pos < names.size()) ? names.get(pos) : I18n.t(lang, "channel");
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            showOverlay();
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP:
                prevChannel();
                return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                nextChannel();
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                // Alterna entre ajustar (sem cortar) e preencher a tela.
                videoView.setFillScreen(!videoView.isFillScreen());
                Toast.makeText(this, I18n.t(lang,
                        videoView.isFillScreen() ? "video_fill" : "video_fit"),
                        Toast.LENGTH_SHORT).show();
                showOverlay();
                return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                togglePause();
                return true;
            case KeyEvent.KEYCODE_MENU:
                cycleSleepTimer();
                return true;
            case KeyEvent.KEYCODE_GUIDE:
            case KeyEvent.KEYCODE_INFO:
            case KeyEvent.KEYCODE_PROG_RED:
                openGuide();
                return true;
            default:
                showOverlay();
                return super.onKeyDown(keyCode, event);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView != null && videoView.isPlaying()) {
            videoView.pause();
            paused = true;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (videoView != null) {
            videoView.stopPlayback();
        }
    }
}
