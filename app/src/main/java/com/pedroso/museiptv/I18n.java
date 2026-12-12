package com.pedroso.museiptv;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

/** Textos do app em português, inglês e espanhol (escolhidos nas Configurações). */
public class I18n {

    public static final String PREFS = "museiptv";
    public static final String KEY_LANG = "language";
    public static final String[] LANGS = {"pt", "en", "es"};
    public static final String[] LANG_NAMES = {"Português", "English", "Español"};

    private static final Map<String, String[]> T = new HashMap<String, String[]>();

    private static void put(String key, String pt, String en, String es) {
        T.put(key, new String[]{pt, en, es});
    }

    static {
        put("search_hint", "Buscar canal…", "Search channel…", "Buscar canal…");
        put("favorite", "★ Favoritar", "★ Favorite", "★ Favorito");
        put("refresh", "Atualizar", "Refresh", "Actualizar");
        put("settings", "Configurações", "Settings", "Ajustes");
        put("categories", "CATEGORIAS", "CATEGORIES", "CATEGORÍAS");
        put("categories_hint", "Use ↑ ↓ para escolher  •  → para ver os canais",
                "Use ↑ ↓ to choose  •  → to see channels",
                "Usa ↑ ↓ para elegir  •  → para ver los canales");
        put("channels", "canais", "channels", "canales");
        put("loading", "Carregando canais…", "Loading channels…", "Cargando canales…");
        put("updating", "Atualizando lista de canais…", "Updating channel list…",
                "Actualizando la lista de canales…");
        put("loaded", "Lista carregada: %d canais (%s)", "List loaded: %d channels (%s)",
                "Lista cargada: %d canales (%s)");
        put("from_internet", "lista atualizada da internet", "updated list from the internet",
                "lista actualizada de internet");
        put("from_cache", "última lista salva no aparelho", "last list saved on the device",
                "última lista guardada en el dispositivo");
        put("from_embedded", "lista embutida no app (sem internet)",
                "list built into the app (no internet)",
                "lista integrada en la app (sin internet)");
        put("load_failed", "Não foi possível carregar a lista de canais. Verifique a internet e toque em Atualizar.",
                "Could not load the channel list. Check the internet and tap Refresh.",
                "No se pudo cargar la lista de canales. Revisa internet y toca Actualizar.");
        put("no_favorites", "Nenhum favorito ainda. Selecione um canal e toque em ★ Favoritar (ou no botão Menu do controle).",
                "No favorites yet. Select a channel and tap ★ Favorite (or the Menu button on the remote).",
                "Aún no hay favoritos. Selecciona un canal y toca ★ Favorito (o el botón Menú del control).");
        put("no_results", "Nenhum canal encontrado para essa busca.",
                "No channels found for this search.",
                "No se encontraron canales para esta búsqueda.");
        put("select_first", "Selecione um canal primeiro", "Select a channel first",
                "Selecciona un canal primero");
        put("added_fav", "Adicionado aos favoritos: ", "Added to favorites: ",
                "Añadido a favoritos: ");
        put("removed_fav", "Removido dos favoritos: ", "Removed from favorites: ",
                "Eliminado de favoritos: ");
        put("footer", "↑ ↓  escolher categoria ou canal      →  ir para os canais      ←  voltar      OK  assistir      Menu  favoritar",
                "↑ ↓  choose category or channel      →  go to channels      ←  back      OK  watch      Menu  favorite",
                "↑ ↓  elegir categoría o canal      →  ir a los canales      ←  volver      OK  ver      Menú  favorito");
        put("favorites", "Favoritos", "Favorites", "Favoritos");
        put("all_channels", "Todos os canais", "All channels", "Todos los canales");
        // Player
        put("player_hint", "↑ ↓ trocar de canal  •  ← → ajustar/preencher  •  OK pausar  •  Voltar sair",
                "↑ ↓ change channel  •  ← → fit/fill  •  OK pause  •  Back exit",
                "↑ ↓ cambiar de canal  •  ← → ajustar/llenar  •  OK pausar  •  Atrás salir");
        put("paused", "Pausado", "Paused", "Pausado");
        put("channel", "Canal", "Channel", "Canal");
        put("unavailable", "Canal indisponível no momento.\nPressione ↑ ou ↓ para trocar de canal, ou Voltar para escolher outro.",
                "Channel unavailable right now.\nPress ↑ or ↓ to change channel, or Back to choose another.",
                "Canal no disponible ahora.\nPulsa ↑ o ↓ para cambiar de canal, o Atrás para elegir otro.");
        put("video_fit", "Vídeo ajustado à tela (sem cortar)", "Video fitted to screen (no cropping)",
                "Video ajustado a la pantalla (sin recortar)");
        put("video_fill", "Vídeo preenchendo a tela (pode cortar as bordas)",
                "Video filling the screen (edges may be cropped)",
                "Video llenando la pantalla (puede recortar los bordes)");
        // Configurações
        put("language", "IDIOMA", "LANGUAGE", "IDIOMA");
        put("language_hint", "↑ ↓ e OK para escolher", "↑ ↓ and OK to choose",
                "↑ ↓ y OK para elegir");
        put("playlists", "LISTAS DE CANAIS", "CHANNEL LISTS", "LISTAS DE CANALES");
        put("playlists_hint", "Só 1 lista fica ativa por vez  •  OK ativa a lista escolhida",
                "Only 1 list is active at a time  •  OK activates the chosen list",
                "Solo 1 lista está activa a la vez  •  OK activa la lista elegida");
        put("active", "ATIVA", "ACTIVE", "ACTIVA");
        put("add_playlist", "+ Cadastrar lista", "+ Add playlist", "+ Añadir lista");
        put("delete_playlist", "Excluir lista selecionada", "Delete selected list",
                "Eliminar lista seleccionada");
        put("playlist_name", "Nome da lista (ex.: Minha lista)", "List name (e.g. My list)",
                "Nombre de la lista (ej.: Mi lista)");
        put("playlist_url", "Endereço da lista M3U (https://…)", "M3U list address (https://…)",
                "Dirección de la lista M3U (https://…)");
        put("save", "Salvar e ativar", "Save and activate", "Guardar y activar");
        put("cancel", "Cancelar", "Cancel", "Cancelar");
        put("invalid_url", "Endereço inválido. Cole um link M3U começando com http:// ou https://",
                "Invalid address. Paste an M3U link starting with http:// or https://",
                "Dirección no válida. Pega un enlace M3U que empiece con http:// o https://");
        put("list_added", "Lista cadastrada e ativada: ", "List added and activated: ",
                "Lista añadida y activada: ");
        put("list_activated", "Lista ativa: ", "Active list: ", "Lista activa: ");
        put("list_deleted", "Lista excluída: ", "List deleted: ", "Lista eliminada: ");
        put("only_custom_delete", "Só dá para excluir listas cadastradas por você",
                "Only lists you added can be deleted",
                "Solo se pueden eliminar listas añadidas por ti");
        put("settings_footer", "Voltar  retorna aos canais  •  as mudanças valem na hora",
                "Back  returns to channels  •  changes apply right away",
                "Atrás  vuelve a los canales  •  los cambios se aplican al instante");
        put("default_tag", "padrão", "default", "predeterminada");
        put("custom_tag", "cadastrada por você", "added by you", "añadida por ti");
    }

    public static String lang(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String lang = prefs.getString(KEY_LANG, "pt");
        if (!"en".equals(lang) && !"es".equals(lang)) lang = "pt";
        return lang;
    }

    public static int index(String lang) {
        if ("en".equals(lang)) return 1;
        if ("es".equals(lang)) return 2;
        return 0;
    }

    public static String t(String lang, String key) {
        String[] v = T.get(key);
        if (v == null) return key;
        return v[index(lang)];
    }
}
