package com.pedroso.museiptv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {

    /** Lista padrão (Free-TV/IPTV); outras listas ficam nas Configurações. */
    public static final String PLAYLIST_URL =
            "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8";

    // Mesmo arquivo de preferências da v1: favoritos são preservados na atualização.
    private static final String PREFS = "museiptv";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_LAST_CATEGORY = "last_category";
    private static final String CAT_FAVORITES = "★ Favoritos";
    private static final String CAT_ALL = "Todos os canais";

    private ListView categoryList;
    private ListView channelList;
    private EditText searchBox;
    private TextView countText;
    private TextView currentCountryText;
    private TextView statusText;
    private ProgressBar progressBar;
    private Button refreshButton;
    private Button favoriteButton;
    private Button settingsButton;
    private Button guideButton;
    private Button aboutButton;
    private String lang = "pt";
    private String loadedPlaylistId = null;

    private List<Channel> allChannels = new ArrayList<Channel>();
    private List<Channel> shownChannels = new ArrayList<Channel>();
    private List<String> categories = new ArrayList<String>();
    private String currentCategory = "Brazil";
    private String currentQuery = "";
    private int selectedChannelPos = -1;

    private ChannelAdapter channelAdapter;
    private CategoryAdapter categoryAdapter;
    private boolean playlistReady = false;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        lang = I18n.lang(this);
        // Reabre no último país escolhido (na primeira vez, Brasil).
        currentCategory = prefs.getString(KEY_LAST_CATEGORY, "Brazil");

        categoryList = findViewById(R.id.category_list);
        channelList = findViewById(R.id.channel_list);
        searchBox = findViewById(R.id.search_box);
        countText = findViewById(R.id.count_text);
        currentCountryText = findViewById(R.id.current_country);
        statusText = findViewById(R.id.status_text);
        progressBar = findViewById(R.id.progress_bar);
        refreshButton = findViewById(R.id.refresh_button);
        favoriteButton = findViewById(R.id.favorite_button);
        settingsButton = findViewById(R.id.settings_button);
        guideButton = findViewById(R.id.guide_button);
        aboutButton = findViewById(R.id.about_button);

        channelAdapter = new ChannelAdapter(this, shownChannels, getFavorites());
        channelAdapter.setLang(lang);
        channelList.setAdapter(channelAdapter);

        categoryAdapter = new CategoryAdapter(this, categories);
        categoryAdapter.setLang(lang);
        categoryList.setAdapter(categoryAdapter);

        // Só mover com ↑ ↓ já escolhe o país e troca os canais na hora.
        // OK ou → vai para a lista de canais.
        categoryList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                categoryAdapter.setFocusedPos(categoryList.hasFocus() ? position : -1);
                categoryAdapter.setSelectedPos(position);
                if (!playlistReady || position < 0 || position >= categories.size()) return;
                String chosen = categories.get(position);
                if (!chosen.equals(currentCategory)) {
                    currentCategory = chosen;
                    prefs.edit().putString(KEY_LAST_CATEGORY, chosen).apply();
                    applyFilter();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                categoryAdapter.setFocusedPos(-1);
            }
        });

        categoryList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < categories.size()
                        && !categories.get(position).equals(currentCategory)) {
                    // Toque (celular/tablet): seleciona a categoria tocada.
                    currentCategory = categories.get(position);
                    prefs.edit().putString(KEY_LAST_CATEGORY, currentCategory).apply();
                    categoryAdapter.setSelectedPos(position);
                    applyFilter();
                    return;
                }
                channelList.requestFocus();
                if (!shownChannels.isEmpty()) channelList.setSelection(0);
            }
        });

        // O destaque laranja acompanha o foco: só uma lista "acesa" por vez.
        categoryList.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                int pos = categories.indexOf(currentCategory);
                categoryAdapter.setFocusedPos(hasFocus ? pos : -1);
                categoryAdapter.setSelectedPos(pos);
                if (hasFocus && pos >= 0) categoryList.setSelection(pos);
            }
        });
        channelList.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    channelAdapter.setFocusedPos(-1);
                } else if (selectedChannelPos >= 0) {
                    channelAdapter.setFocusedPos(selectedChannelPos);
                }
            }
        });

        channelList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                openPlayer(position);
            }
        });

        channelList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedChannelPos = position;
                channelAdapter.setFocusedPos(channelList.hasFocus() ? position : -1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedChannelPos = -1;
                channelAdapter.setFocusedPos(-1);
            }
        });

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                currentQuery = s.toString().trim();
                applyFilter();
            }
        });

        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, I18n.t(lang, "updating"), Toast.LENGTH_SHORT).show();
                loadPlaylist(true);
            }
        });

        favoriteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleFavoriteSelected();
            }
        });

        guideButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGuideSelected();
            }
        });

        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });

        aboutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAbout();
            }
        });

        applyTexts();
        loadPlaylist(false);
        checkForUpdate();
    }

    /** Tela "Sobre": versão, desenvolvedor e endereço do GitHub. Fecha com Voltar ou OK. */
    private void showAbout() {
        String version = "3.4";
        try {
            version = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
        }
        new AlertDialog.Builder(this)
                .setTitle(I18n.t(lang, "about_title"))
                .setMessage(String.format(I18n.t(lang, "about_body"), version))
                .setPositiveButton(I18n.t(lang, "about_close"), null)
                .show();
    }

    /** Aplica o idioma escolhido nas Configurações em todos os textos fixos. */
    private void applyTexts() {
        searchBox.setHint(I18n.t(lang, "search_hint"));
        // Menu de cima só com ícones (sem texto), na TV e no celular;
        // o nome de cada botão fica no contentDescription (acessibilidade).
        favoriteButton.setText(I18n.t(lang, "favorite"));
        refreshButton.setText(I18n.t(lang, "refresh"));
        settingsButton.setText(I18n.t(lang, "settings"));
        guideButton.setText(I18n.t(lang, "guide"));
        aboutButton.setText(I18n.t(lang, "about"));
        favoriteButton.setContentDescription(I18n.t(lang, "favorite_name"));
        refreshButton.setContentDescription(I18n.t(lang, "refresh_name"));
        settingsButton.setContentDescription(I18n.t(lang, "settings_name"));
        guideButton.setContentDescription(I18n.t(lang, "guide_name"));
        aboutButton.setContentDescription(I18n.t(lang, "about_title"));
        ((TextView) findViewById(R.id.categories_title)).setText(I18n.t(lang, "categories"));
        ((TextView) findViewById(R.id.categories_hint)).setText(I18n.t(lang, "categories_hint"));
        ((TextView) findViewById(R.id.footer_help)).setText(I18n.t(lang, "footer"));
        channelAdapter.setLang(lang);
        categoryAdapter.setLang(lang);
        categoryAdapter.notifyDataSetChanged();
        channelAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Favoritos podem ter mudado no player; refresca a lista.
        if (channelAdapter != null) {
            channelAdapter.setFavorites(getFavorites());
            channelAdapter.notifyDataSetChanged();
        }
        // Voltando das Configurações: idioma ou lista ativa podem ter mudado.
        String newLang = I18n.lang(this);
        if (!newLang.equals(lang)) {
            lang = newLang;
            applyTexts();
            applyFilter();
        }
        String activeId = Playlists.activeId(this);
        if (loadedPlaylistId != null && !activeId.equals(loadedPlaylistId)) {
            playlistReady = false;
            loadPlaylist(false);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_GUIDE || keyCode == KeyEvent.KEYCODE_INFO) {
            openGuideSelected();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            toggleFavoriteSelected();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BACK && !categoryList.hasFocus()) {
            categoryList.requestFocus();
            int pos = categories.indexOf(currentCategory);
            if (pos >= 0) categoryList.setSelection(pos);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void toggleFavoriteSelected() {
        if (selectedChannelPos < 0 || selectedChannelPos >= shownChannels.size()) {
            Toast.makeText(this, I18n.t(lang, "select_first"), Toast.LENGTH_SHORT).show();
            return;
        }
        Channel ch = shownChannels.get(selectedChannelPos);
        Set<String> favs = getFavorites();
        if (favs.contains(ch.id)) {
            favs.remove(ch.id);
            Toast.makeText(this, I18n.t(lang, "removed_fav") + ch.name, Toast.LENGTH_SHORT).show();
        } else {
            favs.add(ch.id);
            Toast.makeText(this, I18n.t(lang, "added_fav") + ch.name, Toast.LENGTH_SHORT).show();
        }
        saveFavorites(favs);
        channelAdapter.setFavorites(favs);
        channelAdapter.notifyDataSetChanged();
        if (CAT_FAVORITES.equals(currentCategory)) {
            applyFilter();
        }
    }

    private Set<String> getFavorites() {
        return new HashSet<String>(prefs.getStringSet(KEY_FAVORITES, new HashSet<String>()));
    }

    private void saveFavorites(Set<String> favs) {
        prefs.edit().putStringSet(KEY_FAVORITES, favs).apply();
    }

    /** Carrega a lista ativa em segundo plano: baixa a versão atual e,
     *  se não houver internet, usa a última cópia salva no aparelho
     *  (ou a cópia embutida, no caso da lista padrão). */
    private void loadPlaylist(final boolean forceDownload) {
        final Playlists.Source source = Playlists.active(this);
        loadedPlaylistId = source.id;
        setLoading(true, I18n.t(lang, "loading"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Channel> loaded = null;
                String origin = "from_internet";
                try {
                    byte[] data = downloadBytes(source.url);
                    loaded = PlaylistParser.parse(new ByteArrayInputStream(data));
                    if (!loaded.isEmpty()) saveCache(source.id, data);
                } catch (Exception e) {
                    loaded = null;
                }
                if (loaded == null || loaded.isEmpty()) {
                    loaded = loadCache(source.id);
                    origin = "from_cache";
                }
                if ((loaded == null || loaded.isEmpty())
                        && Playlists.DEFAULT_ID.equals(source.id)) {
                    try {
                        InputStream in = getAssets().open("playlist.m3u8");
                        loaded = PlaylistParser.parse(in);
                        origin = "from_embedded";
                    } catch (Exception e) {
                        loaded = new ArrayList<Channel>();
                    }
                }
                if (loaded == null) loaded = new ArrayList<Channel>();
                final List<Channel> result = loaded;
                final String originKey = origin;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        onPlaylistLoaded(result, originKey);
                    }
                });
            }
        }).start();
    }

    private byte[] downloadBytes(String address) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(address);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(60000);
            conn.setRequestProperty("User-Agent", "p3TV/3.0");
            conn.connect();
            if (conn.getResponseCode() != 200) {
                throw new RuntimeException("HTTP " + conn.getResponseCode());
            }
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            return out.toByteArray();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private File cacheFile(String playlistId) {
        return new File(getFilesDir(), "playlist_" + playlistId.hashCode() + ".m3u");
    }

    private void saveCache(String playlistId, byte[] data) {
        try {
            FileOutputStream out = new FileOutputStream(cacheFile(playlistId));
            out.write(data);
            out.close();
        } catch (Exception ignored) {
        }
    }

    private List<Channel> loadCache(String playlistId) {
        try {
            File file = cacheFile(playlistId);
            if (!file.exists()) return null;
            return PlaylistParser.parse(new FileInputStream(file));
        } catch (Exception e) {
            return null;
        }
    }

    private void onPlaylistLoaded(List<Channel> loaded, String originKey) {
        allChannels = loaded;
        buildCategories();
        setLoading(false, null);
        if (allChannels.isEmpty()) {
            statusText.setVisibility(View.VISIBLE);
            statusText.setText(I18n.t(lang, "load_failed"));
            countText.setText("0 " + I18n.t(lang, "channels"));
            return;
        }
        statusText.setVisibility(View.GONE);
        Toast.makeText(this, String.format(I18n.t(lang, "loaded"),
                        allChannels.size(), I18n.t(lang, originKey)),
                Toast.LENGTH_LONG).show();
        playlistReady = true;
        applyFilter();
        // Volta exatamente para o último país escolhido, já destacado.
        final int pos = Math.max(0, categories.indexOf(currentCategory));
        categoryAdapter.setSelectedPos(pos);
        categoryAdapter.setFocusedPos(pos);
        categoryList.requestFocus();
        categoryList.post(new Runnable() {
            @Override public void run() {
                categoryList.setSelection(pos);
                categoryList.requestFocus();
            }
        });
    }

    private void buildCategories() {
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
        for (Channel ch : allChannels) {
            Integer n = counts.get(ch.group);
            counts.put(ch.group, n == null ? 1 : n + 1);
        }
        List<String> groups = new ArrayList<String>(counts.keySet());
        // Brasil primeiro (o usuário é do Brasil), depois em ordem alfabética.
        Collections.sort(groups, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                boolean aBr = a.equalsIgnoreCase("Brazil") || a.equalsIgnoreCase("Brasil");
                boolean bBr = b.equalsIgnoreCase("Brazil") || b.equalsIgnoreCase("Brasil");
                if (aBr && !bBr) return -1;
                if (bBr && !aBr) return 1;
                return a.compareToIgnoreCase(b);
            }
        });
        categories.clear();
        categories.add(CAT_FAVORITES);
        categories.add(CAT_ALL);
        categories.addAll(groups);
        Map<String, Integer> withCounts = new LinkedHashMap<String, Integer>(counts);
        withCounts.put(CAT_FAVORITES, getFavorites().size());
        withCounts.put(CAT_ALL, allChannels.size());
        categoryAdapter.setCounts(withCounts);
        categoryAdapter.notifyDataSetChanged();
        if (!categories.contains(currentCategory)) {
            currentCategory = categories.contains("Brazil") ? "Brazil" : CAT_ALL;
        }
    }

    private void applyFilter() {
        shownChannels.clear();
        Set<String> favs = getFavorites();
        String q = currentQuery.toLowerCase();
        for (Channel ch : allChannels) {
            if (CAT_FAVORITES.equals(currentCategory)) {
                if (!favs.contains(ch.id)) continue;
            } else if (!CAT_ALL.equals(currentCategory)) {
                if (!ch.group.equals(currentCategory)) continue;
            }
            if (!q.isEmpty() && ch.name.toLowerCase().indexOf(q) < 0) continue;
            shownChannels.add(ch);
        }
        channelAdapter.notifyDataSetChanged();
        currentCountryText.setText(CountryNames.flag(currentCategory) + "  "
                + CountryNames.label(currentCategory, lang));
        countText.setText(shownChannels.size() + " " + I18n.t(lang, "channels"));
        selectedChannelPos = shownChannels.isEmpty() ? -1 : 0;
        channelAdapter.setFocusedPos(channelList.hasFocus() ? selectedChannelPos : -1);
        if (!shownChannels.isEmpty()) channelList.setSelection(0);
        if (shownChannels.isEmpty() && !allChannels.isEmpty()) {
            statusText.setVisibility(View.VISIBLE);
            if (CAT_FAVORITES.equals(currentCategory)) {
                statusText.setText(I18n.t(lang, "no_favorites"));
            } else {
                statusText.setText(I18n.t(lang, "no_results"));
            }
        } else {
            statusText.setVisibility(View.GONE);
        }
    }

    private void setLoading(boolean loading, String message) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading && message != null) {
            statusText.setVisibility(View.VISIBLE);
            statusText.setText(message);
        }
    }

    private void openPlayer(int position) {
        if (position < 0 || position >= shownChannels.size()) return;
        ArrayList<String> urls = new ArrayList<String>();
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<String> tvgIds = new ArrayList<String>();
        ArrayList<String> countries = new ArrayList<String>();
        for (Channel ch : shownChannels) {
            urls.add(ch.url);
            names.add(ch.name);
            tvgIds.add(ch.tvgId);
            countries.add(ch.country);
        }
        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putStringArrayListExtra("urls", urls);
        intent.putStringArrayListExtra("names", names);
        intent.putStringArrayListExtra("tvg_ids", tvgIds);
        intent.putStringArrayListExtra("countries", countries);
        intent.putStringArrayListExtra("epg_urls",
                new ArrayList<String>(PlaylistParser.lastEpgUrls));
        intent.putExtra("pos", position);
        startActivity(intent);
    }

    /** Guia de programação do canal selecionado, em tela separada. */
    private void openGuideSelected() {
        if (selectedChannelPos < 0 || selectedChannelPos >= shownChannels.size()) {
            Toast.makeText(this, I18n.t(lang, "select_first"), Toast.LENGTH_SHORT).show();
            return;
        }
        Channel ch = shownChannels.get(selectedChannelPos);
        Intent intent = new Intent(this, GuideActivity.class);
        intent.putExtra("name", ch.name);
        intent.putExtra("tvg_id", ch.tvgId);
        intent.putExtra("country", ch.country);
        intent.putStringArrayListExtra("epg_urls",
                new ArrayList<String>(PlaylistParser.lastEpgUrls));
        startActivity(intent);
    }

    /** Avisa uma vez quando sai versão nova no GitHub. */
    private void checkForUpdate() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(
                            "https://api.github.com/repos/pedropaulonet/p3tv/releases/latest")
                            .openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("User-Agent", "p3TV/3.4");
                    if (conn.getResponseCode() != 200) return;
                    InputStream in = conn.getInputStream();
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    int n;
                    while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
                    in.close();
                    String json = out.toString("UTF-8");
                    java.util.regex.Matcher m = java.util.regex.Pattern
                            .compile("\"tag_name\"\\s*:\\s*\"v?([0-9.]+)\"").matcher(json);
                    if (!m.find()) return;
                    final String latest = m.group(1);
                    String current = getPackageManager()
                            .getPackageInfo(getPackageName(), 0).versionName;
                    if (!isNewer(latest, current)) return;
                    if (latest.equals(prefs.getString("update_notified", ""))) return;
                    prefs.edit().putString("update_notified", latest).apply();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            new android.app.AlertDialog.Builder(MainActivity.this)
                                    .setTitle(I18n.t(lang, "update_title"))
                                    .setMessage(String.format(
                                            I18n.t(lang, "update_body"), latest))
                                    .setPositiveButton(I18n.t(lang, "update_yes"),
                                            new android.content.DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(
                                                        android.content.DialogInterface d,
                                                        int which) {
                                                    startActivity(new Intent(Intent.ACTION_VIEW,
                                                            android.net.Uri.parse(
                                                            "https://github.com/pedropaulonet/p3tv/releases/latest")));
                                                }
                                            })
                                    .setNegativeButton(I18n.t(lang, "update_later"), null)
                                    .show();
                        }
                    });
                } catch (Exception ignored) {
                }
            }
        }).start();
    }

    private boolean isNewer(String latest, String current) {
        try {
            String[] a = latest.split("\\.");
            String[] b = current.split("\\.");
            for (int i = 0; i < Math.max(a.length, b.length); i++) {
                int x = i < a.length ? Integer.parseInt(a[i]) : 0;
                int y = i < b.length ? Integer.parseInt(b[i]) : 0;
                if (x != y) return x > y;
            }
        } catch (Exception ignored) {
        }
        return false;
    }
}
