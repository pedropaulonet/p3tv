package com.pedroso.museiptv;

import java.util.HashMap;
import java.util.Map;

/** Nome em português + código do país (BR, AR, US...) para as categorias.
 *  Código em texto, e não emoji de bandeira, porque o Fire TV antigo
 *  não desenha bandeiras — mostra caixinhas vazias. */
public class CountryNames {

    private static final Map<String, String[]> MAP = new HashMap<String, String[]>();

    private static void put(String group, String flag, String pt) {
        MAP.put(group, new String[]{flag, pt});
    }

    static {
        put("Brazil", "🇧🇷", "Brasil");
        put("USA", "🇺🇸", "Estados Unidos");
        put("UK", "🇬🇧", "Reino Unido");
        put("Portugal", "🇵🇹", "Portugal");
        put("Spain", "🇪🇸", "Espanha");
        put("Italy", "🇮🇹", "Itália");
        put("France", "🇫🇷", "França");
        put("Germany", "🇩🇪", "Alemanha");
        put("Argentina", "🇦🇷", "Argentina");
        put("Chile", "🇨🇱", "Chile");
        put("Mexico", "🇲🇽", "México");
        put("Peru", "🇵🇪", "Peru");
        put("Paraguay", "🇵🇾", "Paraguai");
        put("Venezuela", "🇻🇪", "Venezuela");
        put("Costa Rica", "🇨🇷", "Costa Rica");
        put("Dominican Republic", "🇩🇴", "Rep. Dominicana");
        put("Canada", "🇨🇦", "Canadá");
        put("Australia", "🇦🇺", "Austrália");
        put("Poland", "🇵🇱", "Polônia");
        put("Hungary", "🇭🇺", "Hungria");
        put("Greece", "🇬🇷", "Grécia");
        put("Russia", "🇷🇺", "Rússia");
        put("Ukraine", "🇺🇦", "Ucrânia");
        put("Mongolia", "🇲🇳", "Mongólia");
        put("United Arab Emirates", "🇦🇪", "Emirados Árabes");
        put("India", "🇮🇳", "Índia");
        put("North Macedonia", "🇲🇰", "Macedônia do Norte");
        put("Finland", "🇫🇮", "Finlândia");
        put("Czech Republic", "🇨🇿", "Rep. Tcheca");
        put("Iran", "🇮🇷", "Irã");
        put("Korea", "🇰🇷", "Coreia do Sul");
        put("North Korea", "🇰🇵", "Coreia do Norte");
        put("日本 / Japan", "🇯🇵", "Japão");
        put("China", "🇨🇳", "China");
        put("Somalia", "🇸🇴", "Somália");
        put("Croatia", "🇭🇷", "Croácia");
        put("Ireland", "🇮🇪", "Irlanda");
        put("Belarus", "🇧🇾", "Belarus");
        put("Albania", "🇦🇱", "Albânia");
        put("Turkey", "🇹🇷", "Turquia");
        put("Romania", "🇷🇴", "Romênia");
        put("Sweden", "🇸🇪", "Suécia");
        put("Saudi Arabia", "🇸🇦", "Arábia Saudita");
        put("Iraq", "🇮🇶", "Iraque");
        put("Taiwan", "🇹🇼", "Taiwan");
        put("Netherlands", "🇳🇱", "Holanda");
        put("Qatar", "🇶🇦", "Catar");
        put("Nigeria", "🇳🇬", "Nigéria");
        put("Egypt", "🇪🇬", "Egito");
        put("Denmark", "🇩🇰", "Dinamarca");
        put("Georgia", "🇬🇪", "Geórgia");
        put("Bosnia and Herzegovina", "🇧🇦", "Bósnia");
        put("Azerbaijan", "🇦🇿", "Azerbaijão");
        put("Lithuania", "🇱🇹", "Lituânia");
        put("Belgium", "🇧🇪", "Bélgica");
        put("Serbia", "🇷🇸", "Sérvia");
        put("Austria", "🇦🇹", "Áustria");
        put("Turkmenistan", "🇹🇲", "Turcomenistão");
        put("Slovakia", "🇸🇰", "Eslováquia");
        put("Israel", "🇮🇱", "Israel");
        put("Estonia", "🇪🇪", "Estônia");
        put("Cyprus", "🇨🇾", "Chipre");
        put("Bulgaria", "🇧🇬", "Bulgária");
        put("Trinidad", "🇹🇹", "Trinidad e Tobago");
        put("Switzerland", "🇨🇭", "Suíça");
        put("Norway", "🇳🇴", "Noruega");
        put("Macau", "🇲🇴", "Macau");
        put("Latvia", "🇱🇻", "Letônia");
        put("Kenya", "🇰🇪", "Quênia");
        put("Hong Kong", "🇭🇰", "Hong Kong");
        put("Montenegro", "🇲🇪", "Montenegro");
        put("Malta", "🇲🇹", "Malta");
        put("Luxembourg", "🇱🇺", "Luxemburgo");
        put("Kazakhstan", "🇰🇿", "Cazaquistão");
        put("Indonesia", "🇮🇩", "Indonésia");
        put("Iceland", "🇮🇸", "Islândia");
        put("San Marino", "🇸🇲", "San Marino");
        put("Monaco", "🇲🇨", "Mônaco");
        put("Greenland", "🇬🇱", "Groenlândia");
        put("Faroe Islands", "🇫🇴", "Ilhas Faroé");
        put("Chad", "🇹🇩", "Chade");
        put("Slovenia", "🇸🇮", "Eslovênia");
        put("Kosovo", "🇽🇰", "Kosovo");
        put("Andorra", "🇦🇩", "Andorra");
        put("News", "📰", "Notícias");
        put("News (AR)", "📰", "Notícias (árabe)");
        put("News (ES)", "📰", "Notícias (espanhol)");
        put("Business", "💼", "Negócios");
        put("Weather", "🌦", "Tempo");
        put("Music (EN)", "🎵", "Música");
        put("Documentaries (EN)", "🎬", "Documentários");
        put("Documentaries (AR)", "🎬", "Documentários (árabe)");
        put("VOD Italy", "🎬", "Filmes Itália");
        put("VOD Movies (EN)", "🎬", "Filmes");
    }

    private static final Map<String, String> CODES = new HashMap<String, String>();
    static {
        String[][] pairs = {
            {"Brazil","BR"},{"USA","US"},{"UK","GB"},{"Portugal","PT"},{"Spain","ES"},
            {"Italy","IT"},{"France","FR"},{"Germany","DE"},{"Argentina","AR"},
            {"Chile","CL"},{"Mexico","MX"},{"Peru","PE"},{"Paraguay","PY"},
            {"Venezuela","VE"},{"Costa Rica","CR"},{"Dominican Republic","DO"},
            {"Canada","CA"},{"Australia","AU"},{"Poland","PL"},{"Hungary","HU"},
            {"Greece","GR"},{"Russia","RU"},{"Ukraine","UA"},{"Mongolia","MN"},
            {"United Arab Emirates","AE"},{"India","IN"},{"North Macedonia","MK"},
            {"Finland","FI"},{"Czech Republic","CZ"},{"Iran","IR"},{"Korea","KR"},
            {"North Korea","KP"},{"日本 / Japan","JP"},{"China","CN"},{"Somalia","SO"},
            {"Croatia","HR"},{"Ireland","IE"},{"Belarus","BY"},{"Albania","AL"},
            {"Turkey","TR"},{"Romania","RO"},{"Sweden","SE"},{"Saudi Arabia","SA"},
            {"Iraq","IQ"},{"Taiwan","TW"},{"Netherlands","NL"},{"Qatar","QA"},
            {"Nigeria","NG"},{"Egypt","EG"},{"Denmark","DK"},{"Georgia","GE"},
            {"Bosnia and Herzegovina","BA"},{"Azerbaijan","AZ"},{"Lithuania","LT"},
            {"Belgium","BE"},{"Serbia","RS"},{"Austria","AT"},{"Turkmenistan","TM"},
            {"Slovakia","SK"},{"Israel","IL"},{"Estonia","EE"},{"Cyprus","CY"},
            {"Bulgaria","BG"},{"Trinidad","TT"},{"Switzerland","CH"},{"Norway","NO"},
            {"Macau","MO"},{"Latvia","LV"},{"Kenya","KE"},{"Hong Kong","HK"},
            {"Montenegro","ME"},{"Malta","MT"},{"Luxembourg","LU"},{"Kazakhstan","KZ"},
            {"Indonesia","ID"},{"Iceland","IS"},{"San Marino","SM"},{"Monaco","MC"},
            {"Greenland","GL"},{"Faroe Islands","FO"},{"Chad","TD"},{"Slovenia","SI"},
            {"Kosovo","XK"},{"Andorra","AD"},{"News","NEWS"},{"News (AR)","NEWS"},
            {"News (ES)","NEWS"},{"Business","BIZ"},{"Weather","TEMPO"},
            {"Music (EN)","MUS"},{"Documentaries (EN)","DOC"},
            {"Documentaries (AR)","DOC"},{"VOD Italy","VOD"},{"VOD Movies (EN)","VOD"},
            {"General","TV"},{"Undefined","TV"},{"Entertainment","SHOW"},
            {"Movies","FILME"},{"Series","SÉRIE"},{"Religious","FÉ"},{"Kids","KIDS"},
            {"Education","EDU"},{"Sports","ESPORTE"},{"Music","MUS"},
            {"Documentary","DOC"},{"Legislative","GOV"},{"Animation","DESENHO"},
            {"Outdoor","NATUREZA"},{"Comedy","HUMOR"},{"Lifestyle","VIDA"},
            {"Culture","CULTURA"},{"Classic","CLÁSSICO"},{"Travel","VIAGEM"},
            {"Shop","LOJA"},{"Cooking","CULINÁRIA"}
        };
        for (String[] pair : pairs) CODES.put(pair[0], pair[1]);
    }

    /** Código curto do país (BR, AR, US...), ★ para favoritos, ALL para todos. */
    public static String flag(String group) {
        if (group == null) return "TV";
        if (group.startsWith("★")) return "★";
        if (group.equals("Todos os canais")) return "ALL";
        String code = CODES.get(group);
        if (code != null) return code;
        String letters = group.replaceAll("[^A-Za-z]", "");
        return letters.length() >= 2 ? letters.substring(0, 2).toUpperCase() : "TV";
    }

    public static String label(String group) {
        return label(group, "pt");
    }

    // Categorias (listas iptv-org) e países em espanhol: grupo -> {pt, es}
    private static final Map<String, String[]> CATEGORY_LABELS = new HashMap<String, String[]>();
    static {
        String[][] rows = {
            {"General","Geral","General"},{"Undefined","Outros","Otros"},
            {"Entertainment","Entretenimento","Entretenimiento"},
            {"Movies","Filmes","Películas"},{"Series","Séries","Series"},
            {"Religious","Religioso","Religioso"},{"Kids","Infantil","Infantil"},
            {"Education","Educação","Educación"},{"Sports","Esportes","Deportes"},
            {"Music","Música","Música"},{"Documentary","Documentários","Documentales"},
            {"Legislative","Legislativo","Legislativo"},{"Animation","Animação","Animación"},
            {"Outdoor","Natureza","Naturaleza"},{"Comedy","Comédia","Comedia"},
            {"Lifestyle","Estilo de vida","Estilo de vida"},{"Culture","Cultura","Cultura"},
            {"Classic","Clássicos","Clásicos"},{"Travel","Viagem","Viajes"},
            {"Shop","Compras","Compras"},{"Cooking","Culinária","Cocina"},
            {"Brazil","Brasil","Brasil"},{"USA","Estados Unidos","Estados Unidos"},
            {"UK","Reino Unido","Reino Unido"},{"Spain","Espanha","España"},
            {"Italy","Itália","Italia"},{"France","França","Francia"},
            {"Germany","Alemanha","Alemania"},{"Mexico","México","México"},
            {"Peru","Peru","Perú"},{"Paraguay","Paraguai","Paraguay"},
            {"Dominican Republic","Rep. Dominicana","Rep. Dominicana"},
            {"Canada","Canadá","Canadá"},{"Australia","Austrália","Australia"},
            {"Poland","Polônia","Polonia"},{"Hungary","Hungria","Hungría"},
            {"Greece","Grécia","Grecia"},{"Russia","Rússia","Rusia"},
            {"Ukraine","Ucrânia","Ucrania"},{"United Arab Emirates","Emirados Árabes","Emiratos Árabes"},
            {"India","Índia","India"},{"Finland","Finlândia","Finlandia"},
            {"Czech Republic","Rep. Tcheca","Rep. Checa"},{"Iran","Irã","Irán"},
            {"Korea","Coreia do Sul","Corea del Sur"},{"North Korea","Coreia do Norte","Corea del Norte"},
            {"日本 / Japan","Japão","Japón"},{"Croatia","Croácia","Croacia"},
            {"Ireland","Irlanda","Irlanda"},{"Turkey","Turquia","Turquía"},
            {"Romania","Romênia","Rumania"},{"Sweden","Suécia","Suecia"},
            {"Saudi Arabia","Arábia Saudita","Arabia Saudita"},{"Iraq","Iraque","Irak"},
            {"Netherlands","Holanda","Países Bajos"},{"Qatar","Catar","Catar"},
            {"Nigeria","Nigéria","Nigeria"},{"Egypt","Egito","Egipto"},
            {"Denmark","Dinamarca","Dinamarca"},{"Georgia","Geórgia","Georgia"},
            {"Bosnia and Herzegovina","Bósnia","Bosnia"},{"Azerbaijan","Azerbaijão","Azerbaiyán"},
            {"Lithuania","Lituânia","Lituania"},{"Belgium","Bélgica","Bélgica"},
            {"Serbia","Sérvia","Serbia"},{"Austria","Áustria","Austria"},
            {"Slovakia","Eslováquia","Eslovaquia"},{"Estonia","Estônia","Estonia"},
            {"Cyprus","Chipre","Chipre"},{"Bulgaria","Bulgária","Bulgaria"},
            {"Switzerland","Suíça","Suiza"},{"Norway","Noruega","Noruega"},
            {"Latvia","Letônia","Letonia"},{"Kenya","Quênia","Kenia"},
            {"Montenegro","Montenegro","Montenegro"},{"Kazakhstan","Cazaquistão","Kazajistán"},
            {"Indonesia","Indonésia","Indonesia"},{"Iceland","Islândia","Islandia"},
            {"Greenland","Groenlândia","Groenlandia"},{"Faroe Islands","Ilhas Faroé","Islas Feroe"},
            {"Chad","Chade","Chad"},{"Slovenia","Eslovênia","Eslovenia"},
            {"News","Notícias","Noticias"},{"Business","Negócios","Negocios"},
            {"Weather","Tempo","Tiempo"},{"Music (EN)","Música","Música"},
            {"Documentaries (EN)","Documentários","Documentales"},
            {"VOD Italy","Filmes Itália","Películas Italia"},
            {"VOD Movies (EN)","Filmes","Películas"}
        };
        for (String[] row : rows) CATEGORY_LABELS.put(row[0], new String[]{row[1], row[2]});
    }

    public static String label(String group, String lang) {
        if (group == null) return "";
        if (group.startsWith("★")) return I18n.t(lang, "favorites");
        if (group.equals("Todos os canais")) return I18n.t(lang, "all_channels");
        // Grupos combinados da iptv-org, ex.: "Animation;Kids"
        if (group.contains(";")) {
            String[] parts = group.split(";");
            StringBuilder sb = new StringBuilder();
            for (String part : parts) {
                if (sb.length() > 0) sb.append(" • ");
                sb.append(label(part.trim(), lang));
            }
            return sb.toString();
        }
        if ("en".equals(lang)) return group;
        String[] cat = CATEGORY_LABELS.get(group);
        if (cat != null) return "es".equals(lang) ? cat[1] : cat[0];
        String[] v = MAP.get(group);
        return v != null ? v[1] : group;
    }
}
