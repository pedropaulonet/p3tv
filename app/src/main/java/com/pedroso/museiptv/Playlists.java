package com.pedroso.museiptv;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Listas de canais disponíveis nas Configurações. Só 1 fica ativa por vez.
 * A padrão é a Free-TV/IPTV (a mesma das versões anteriores, com cópia
 * embutida no app). As outras são listas públicas e gratuitas do projeto
 * iptv-org, verificadas em 2026-12-12. O usuário também pode cadastrar
 * as próprias listas M3U.
 */
public class Playlists {

    public static final String KEY_ACTIVE = "active_playlist";
    public static final String KEY_CUSTOM = "custom_playlists";
    public static final String DEFAULT_ID = "freetv";

    public static class Source {
        public final String id;
        public final String[] names;        // pt, en, es
        public final String[] descriptions; // pt, en, es
        public final String url;
        public final boolean builtin;

        Source(String id, String[] names, String[] descriptions, String url, boolean builtin) {
            this.id = id;
            this.names = names;
            this.descriptions = descriptions;
            this.url = url;
            this.builtin = builtin;
        }

        public String name(String lang) { return names[I18n.index(lang)]; }
        public String description(String lang) { return descriptions[I18n.index(lang)]; }
    }

    public static List<Source> builtins() {
        List<Source> list = new ArrayList<Source>();
        list.add(new Source(DEFAULT_ID,
                new String[]{"Free-TV (padrão)", "Free-TV (default)", "Free-TV (predeterminada)"},
                new String[]{"Canais por país, com Brasil — a lista de sempre do p3TV",
                        "Channels by country, including Brazil — p3TV's usual list",
                        "Canales por país, con Brasil — la lista de siempre de p3TV"},
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8", true));
        list.add(new Source("iptvorg_br",
                new String[]{"iptv-org — Brasil", "iptv-org — Brazil", "iptv-org — Brasil"},
                new String[]{"Só canais do Brasil, por categoria (filmes, notícias, esportes…)",
                        "Brazilian channels only, by category (movies, news, sports…)",
                        "Solo canales de Brasil, por categoría (películas, noticias, deportes…)"},
                "https://iptv-org.github.io/iptv/countries/br.m3u", true));
        list.add(new Source("iptvorg_por",
                new String[]{"iptv-org — Português", "iptv-org — Portuguese", "iptv-org — Portugués"},
                new String[]{"Canais em português de vários países",
                        "Portuguese-language channels from several countries",
                        "Canales en portugués de varios países"},
                "https://iptv-org.github.io/iptv/languages/por.m3u", true));
        list.add(new Source("iptvorg_spa",
                new String[]{"iptv-org — Espanhol", "iptv-org — Spanish", "iptv-org — Español"},
                new String[]{"Canales en español de varios países",
                        "Spanish-language channels from several countries",
                        "Canales en español de varios países"},
                "https://iptv-org.github.io/iptv/languages/spa.m3u", true));
        list.add(new Source("iptvorg_all",
                new String[]{"iptv-org — Mundo todo", "iptv-org — Whole world", "iptv-org — Todo el mundo"},
                new String[]{"Lista gigante com canais do mundo todo (demora mais para carregar)",
                        "Huge list with channels from all over the world (takes longer to load)",
                        "Lista enorme con canales de todo el mundo (tarda más en cargar)"},
                "https://iptv-org.github.io/iptv/index.m3u", true));
        return list;
    }

    /** Listas embutidas + cadastradas pelo usuário. */
    public static List<Source> all(Context ctx) {
        List<Source> list = builtins();
        SharedPreferences prefs = ctx.getSharedPreferences(I18n.PREFS, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_CUSTOM, "");
        if (saved != null && !saved.isEmpty()) {
            for (String line : saved.split("\n")) {
                String[] parts = line.split("\t", 2);
                if (parts.length == 2 && !parts[1].isEmpty()) {
                    String name = parts[0].isEmpty() ? parts[1] : parts[0];
                    list.add(new Source("custom:" + parts[1],
                            new String[]{name, name, name},
                            new String[]{parts[1], parts[1], parts[1]},
                            parts[1], false));
                }
            }
        }
        return list;
    }

    public static String activeId(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(I18n.PREFS, Context.MODE_PRIVATE);
        return prefs.getString(KEY_ACTIVE, DEFAULT_ID);
    }

    public static Source active(Context ctx) {
        String id = activeId(ctx);
        for (Source s : all(ctx)) {
            if (s.id.equals(id)) return s;
        }
        return builtins().get(0);
    }

    public static void setActive(Context ctx, String id) {
        ctx.getSharedPreferences(I18n.PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_ACTIVE, id).apply();
    }

    /** Cadastra uma lista do usuário e já deixa ela ativa. */
    public static Source addCustom(Context ctx, String name, String url) {
        SharedPreferences prefs = ctx.getSharedPreferences(I18n.PREFS, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_CUSTOM, "");
        String cleanName = name.replace("\t", " ").replace("\n", " ").trim();
        String cleanUrl = url.trim();
        String entry = cleanName + "\t" + cleanUrl;
        if (saved == null || saved.isEmpty()) {
            saved = entry;
        } else if (!saved.contains("\t" + cleanUrl)) {
            saved = saved + "\n" + entry;
        }
        prefs.edit().putString(KEY_CUSTOM, saved).apply();
        Source source = new Source("custom:" + cleanUrl,
                new String[]{cleanName, cleanName, cleanName},
                new String[]{cleanUrl, cleanUrl, cleanUrl}, cleanUrl, false);
        setActive(ctx, source.id);
        return source;
    }

    public static void deleteCustom(Context ctx, Source source) {
        if (source.builtin) return;
        SharedPreferences prefs = ctx.getSharedPreferences(I18n.PREFS, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_CUSTOM, "");
        StringBuilder kept = new StringBuilder();
        if (saved != null) {
            for (String line : saved.split("\n")) {
                if (!line.endsWith("\t" + source.url)) {
                    if (kept.length() > 0) kept.append("\n");
                    kept.append(line);
                }
            }
        }
        prefs.edit().putString(KEY_CUSTOM, kept.toString()).apply();
        if (source.id.equals(activeId(ctx))) {
            setActive(ctx, DEFAULT_ID);
        }
    }
}
