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
        put("favorite", "★", "★", "★");
        put("favorite_name", "Favoritar", "Favorite", "Favorito");
        put("refresh", "↻", "↻", "↻");
        put("refresh_name", "Atualizar", "Refresh", "Actualizar");
        put("settings", "⚙", "⚙", "⚙");
        put("settings_name", "Configurações", "Settings", "Ajustes");
        put("about", "ℹ", "ℹ", "ℹ");
        put("about_title", "ℹ Sobre o p3TV", "ℹ About p3TV", "ℹ Acerca de p3TV");
        put("about_body", "p3TV — versão %s\n\nDesenvolvedor: Pedro Paulo\n\nCódigo-fonte e versões novas no GitHub:\ngithub.com/pedropaulonet/p3tv\n\nLicença MIT — gratuito e de código aberto.",
                "p3TV — version %s\n\nDeveloper: Pedro Paulo\n\nSource code and new versions on GitHub:\ngithub.com/pedropaulonet/p3tv\n\nMIT License — free and open source.",
                "p3TV — versión %s\n\nDesarrollador: Pedro Paulo\n\nCódigo fuente y versiones nuevas en GitHub:\ngithub.com/pedropaulonet/p3tv\n\nLicencia MIT — gratuito y de código abierto.");
        put("about_close", "Fechar", "Close", "Cerrar");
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
        put("player_hint", "↑ ↓ canal  •  ← → ajustar/preencher  •  OK pausar  •  Menu timer  •  Guia programação  •  Voltar sair",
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
        put("guide", "📅", "📅", "📅");
        put("guide_name", "Guia de programação", "Program guide", "Guía de programación");
        put("guide_title", "Guia de programação", "Program guide", "Guía de programación");
        put("guide_loading", "Carregando a programação…", "Loading the guide…",
                "Cargando la guía…");
        put("guide_none", "Não encontrei a programação deste canal no guia.\nNem todos os canais têm guia disponível.",
                "No guide found for this channel.\nNot every channel has a guide.",
                "No se encontró la guía de este canal.\nNo todos los canales tienen guía.");
        put("guide_error", "Não consegui baixar o guia de programação. Verifique a internet e tente de novo.",
                "Could not download the program guide. Check the internet and try again.",
                "No se pudo descargar la guía. Revisa internet e inténtalo de nuevo.");
        put("guide_now", "AGORA", "NOW", "AHORA");
        put("guide_footer", "↑ ↓  ver a programação  •  Voltar  retorna",
                "↑ ↓  browse the guide  •  Back  returns",
                "↑ ↓  ver la guía  •  Atrás  vuelve");
        put("reconnecting", "Reconectando… tentativa %d de %d",
                "Reconnecting… attempt %d of %d", "Reconectando… intento %d de %d");
        put("err_offline", "Sem conexão com a internet no aparelho.",
                "No internet connection on the device.",
                "Sin conexión a internet en el dispositivo.");
        put("err_dns", "Não consegui encontrar o servidor do canal (endereço não resolve).",
                "Could not find the channel server (address does not resolve).",
                "No se encontró el servidor del canal (la dirección no resuelve).");
        put("err_timeout", "O servidor do canal demorou demais para responder.",
                "The channel server took too long to answer.",
                "El servidor del canal tardó demasiado en responder.");
        put("err_http", "O servidor do canal recusou o acesso (erro %d).",
                "The channel server refused access (error %d).",
                "El servidor del canal rechazó el acceso (error %d).");
        put("err_gone", "Este canal saiu do ar no servidor (erro %d).",
                "This channel is gone from the server (error %d).",
                "Este canal ya no está en el servidor (error %d).");
        put("err_ssl", "Problema de segurança (certificado) no servidor do canal.",
                "Security (certificate) problem on the channel server.",
                "Problema de seguridad (certificado) en el servidor del canal.");
        put("err_format", "O canal respondeu, mas o formato do vídeo não é compatível com o aparelho.",
                "The channel answered, but its video format is not compatible with this device.",
                "El canal respondió, pero el formato de video no es compatible con el dispositivo.");
        put("err_unknown", "O canal não respondeu como esperado.",
                "The channel did not answer as expected.",
                "El canal no respondió como se esperaba.");
        put("sleep_off", "Timer desligado", "Sleep timer off", "Temporizador apagado");
        put("sleep_set", "Vai desligar em %d minutos (Menu muda o timer)",
                "Will turn off in %d minutes (Menu changes the timer)",
                "Se apagará en %d minutos (Menú cambia el temporizador)");
        put("sleep_hint", "Menu: timer para desligar", "Menu: sleep timer",
                "Menú: temporizador");
        put("update_title", "Versão nova do p3TV!", "New p3TV version!",
                "¡Nueva versión de p3TV!");
        put("update_body", "Saiu a versão %s. Quer baixar agora?",
                "Version %s is out. Download it now?",
                "Salió la versión %s. ¿Descargarla ahora?");
        put("update_yes", "Baixar", "Download", "Descargar");
        put("update_later", "Depois", "Later", "Después");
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
