package com.pedroso.museiptv;

import android.app.Activity;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

/**
 * Tela do player em tela cheia.
 * Controle remoto: ↑ / ↓ troca de canal, ← / → ajusta/preenche o vídeo
 * (padrão: ajustado, sem cortar), OK pausa/retoma, Voltar volta à lista.
 */
public class PlayerActivity extends Activity {

    private FitVideoView videoView;
    private String lang = "pt";
    private ProgressBar loadingBar;
    private TextView channelNameText;
    private TextView errorText;
    private TextView hintText;

    private ArrayList<String> urls;
    private ArrayList<String> names;
    private int pos = 0;
    private boolean paused = false;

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
        pos = getIntent().getIntExtra("pos", 0);
        if (urls == null || urls.isEmpty()) {
            finish();
            return;
        }
        if (pos < 0) pos = 0;
        if (pos >= urls.size()) pos = urls.size() - 1;

        MediaController controller = new MediaController(this);
        controller.setAnchorView(videoView);
        videoView.setMediaController(controller);

        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                // Ajusta o quadro inteiro na tela, sem cortar as bordas.
                videoView.setVideoSize(mp.getVideoWidth(), mp.getVideoHeight());
                loadingBar.setVisibility(View.GONE);
                errorText.setVisibility(View.GONE);
                hintText.setText(I18n.t(lang, "player_hint"));
                hintText.setVisibility(View.VISIBLE);
                videoView.start();
            }
        });

        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                loadingBar.setVisibility(View.GONE);
                errorText.setVisibility(View.VISIBLE);
                errorText.setText(I18n.t(lang, "unavailable"));
                return true; // erro tratado: não mostra o diálogo padrão
            }
        });

        playChannel(pos);
    }

    private void playChannel(int index) {
        pos = index;
        paused = false;
        String name = (names != null && index < names.size()) ? names.get(index) : I18n.t(lang, "channel");
        channelNameText.setText(name);
        errorText.setVisibility(View.GONE);
        loadingBar.setVisibility(View.VISIBLE);
        hintText.setVisibility(View.GONE);
        videoView.stopPlayback();
        videoView.setVideoURI(Uri.parse(urls.get(index)));
        videoView.requestFocus();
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
        } else {
            videoView.start();
            paused = false;
            channelNameText.setText(currentName());
        }
    }

    private String currentName() {
        return (names != null && pos < names.size()) ? names.get(pos) : I18n.t(lang, "channel");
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
                return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                togglePause();
                return true;
            default:
                return super.onKeyDown(keyCode, event);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView != null) {
            videoView.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (videoView != null) {
            videoView.stopPlayback();
        }
    }
}
