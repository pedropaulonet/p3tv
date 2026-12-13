package com.pedroso.museiptv;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import org.xmlpull.v1.XmlPullParser;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.zip.GZIPInputStream;

import android.util.Xml;

/**
 * Guia de programação (EPG) em tela separada, para o canal selecionado.
 * Baixa o guia XMLTV indicado pela própria lista (x-tvg-url), escolhendo
 * o arquivo do país do canal, e casa o canal pelo tvg-id ou pelo nome.
 */
public class GuideActivity extends Activity {

    private String lang = "pt";
    private TextView statusText;
    private ListView listView;

    static class Programme {
        long start;
        long stop;
        String title = "";
        String desc = "";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guide);
        lang = I18n.lang(this);

        final String channelName = getIntent().getStringExtra("name");
        final String tvgId = getIntent().getStringExtra("tvg_id");
        final String country = getIntent().getStringExtra("country");
        final ArrayList<String> epgUrls = getIntent().getStringArrayListExtra("epg_urls");

        ((TextView) findViewById(R.id.guide_channel)).setText(
                channelName == null ? I18n.t(lang, "channel") : channelName);
        ((TextView) findViewById(R.id.guide_subtitle)).setText(I18n.t(lang, "guide_title"));
        ((TextView) findViewById(R.id.guide_footer)).setText(I18n.t(lang, "guide_footer"));
        statusText = findViewById(R.id.guide_status);
        listView = findViewById(R.id.guide_list);
        statusText.setText(I18n.t(lang, "guide_loading"));

        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Programme> result;
                boolean failed;
                try {
                    String guideUrl = chooseGuideUrl(epgUrls, country);
                    File xml = downloadGuide(guideUrl);
                    result = parseGuide(xml, channelName, tvgId);
                    failed = false;
                } catch (Exception e) {
                    result = null;
                    failed = true;
                }
                final List<Programme> finalResult = result;
                final boolean finalFailed = failed;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showResult(finalResult, finalFailed);
                    }
                });
            }
        }).start();
    }

    private void showResult(List<Programme> programmes, boolean failed) {
        if (failed) {
            statusText.setText(I18n.t(lang, "guide_error"));
            return;
        }
        if (programmes == null || programmes.isEmpty()) {
            statusText.setText(I18n.t(lang, "guide_none"));
            return;
        }
        statusText.setVisibility(View.GONE);
        final long now = System.currentTimeMillis();
        final SimpleDateFormat hour = new SimpleDateFormat("HH:mm", Locale.getDefault());
        ArrayAdapter<Programme> adapter = new ArrayAdapter<Programme>(
                this, R.layout.item_guide, programmes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = convertView;
                if (row == null) {
                    row = getLayoutInflater().inflate(R.layout.item_guide, parent, false);
                }
                Programme pr = getItem(position);
                boolean isNow = pr.start <= now && now < pr.stop;
                TextView time = row.findViewById(R.id.guide_time);
                TextView title = row.findViewById(R.id.guide_prog_title);
                TextView desc = row.findViewById(R.id.guide_prog_desc);
                time.setText(hour.format(new Date(pr.start)) + "–"
                        + hour.format(new Date(pr.stop)));
                title.setText((isNow ? "▶ " + I18n.t(lang, "guide_now") + "  " : "") + pr.title);
                desc.setText(pr.desc);
                desc.setVisibility(pr.desc.isEmpty() ? View.GONE : View.VISIBLE);
                row.setBackgroundColor(isNow ? 0xFFB34700 : 0x00000000);
                return row;
            }
        };
        listView.setAdapter(adapter);
        // Já abre posicionado no programa atual.
        for (int i = 0; i < programmes.size(); i++) {
            if (programmes.get(i).stop > now) {
                listView.setSelection(Math.max(0, i));
                break;
            }
        }
        listView.requestFocus();
    }

    /** Escolhe o arquivo do guia do país do canal (ex.: ..._BR1.xml.gz). */
    private String chooseGuideUrl(ArrayList<String> epgUrls, String country) {
        if (epgUrls != null && country != null && country.length() == 2) {
            String marker = "_" + country.toUpperCase() + "1";
            String marker2 = "_" + country.toUpperCase();
            for (String u : epgUrls) {
                if (u.toUpperCase().contains(marker)) return u;
            }
            for (String u : epgUrls) {
                if (u.toUpperCase().contains(marker2)) return u;
            }
        }
        if (epgUrls != null && !epgUrls.isEmpty()) {
            // Sem país conhecido: guia do Brasil é o padrão do app.
            for (String u : epgUrls) {
                if (u.toUpperCase().contains("_BR")) return u;
            }
            return epgUrls.get(0);
        }
        return "https://epgshare01.online/epgshare01/epg_ripper_BR1.xml.gz";
    }

    /** Baixa o guia (com cache de 12 horas no aparelho). */
    private File downloadGuide(String address) throws Exception {
        File cache = new File(getFilesDir(), "epg_" + address.hashCode() + ".xml");
        if (cache.exists() && System.currentTimeMillis() - cache.lastModified() < 12L * 3600 * 1000) {
            return cache;
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(address).openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(60000);
            conn.setRequestProperty("User-Agent", "p3TV/3.3");
            conn.connect();
            if (conn.getResponseCode() != 200) {
                throw new RuntimeException("HTTP " + conn.getResponseCode());
            }
            InputStream in = new BufferedInputStream(conn.getInputStream());
            if (address.endsWith(".gz")) in = new GZIPInputStream(in);
            File tmp = new File(getFilesDir(), "epg_tmp.xml");
            FileOutputStream out = new FileOutputStream(tmp);
            byte[] buffer = new byte[16384];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            out.close();
            in.close();
            if (cache.exists()) cache.delete();
            tmp.renameTo(cache);
            return cache;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** Lê o XMLTV e devolve a programação do canal (hoje em diante). */
    private List<Programme> parseGuide(File xml, String channelName, String tvgId)
            throws Exception {
        Map<String, String> displayNames = new HashMap<String, String>();
        List<Programme> all = new ArrayList<Programme>();
        Map<String, List<Programme>> byChannel = new HashMap<String, List<Programme>>();

        XmlPullParser parser = Xml.newPullParser();
        FileInputStream in = new FileInputStream(xml);
        parser.setInput(in, null);
        int event = parser.getEventType();
        String currentChannelId = null;
        Programme current = null;
        String currentTag = null;
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                String tag = parser.getName();
                if ("channel".equals(tag)) {
                    currentChannelId = parser.getAttributeValue(null, "id");
                } else if ("programme".equals(tag)) {
                    current = new Programme();
                    current.start = parseXmltvTime(parser.getAttributeValue(null, "start"));
                    current.stop = parseXmltvTime(parser.getAttributeValue(null, "stop"));
                    String ch = parser.getAttributeValue(null, "channel");
                    List<Programme> list = byChannel.get(ch);
                    if (list == null) {
                        list = new ArrayList<Programme>();
                        byChannel.put(ch, list);
                    }
                    list.add(current);
                }
                currentTag = tag;
            } else if (event == XmlPullParser.TEXT) {
                String text = parser.getText();
                if (text != null) {
                    text = text.trim();
                    if ("display-name".equals(currentTag) && currentChannelId != null
                            && !displayNames.containsKey(currentChannelId)) {
                        displayNames.put(currentChannelId, text);
                    } else if (current != null && "title".equals(currentTag)) {
                        current.title = text;
                    } else if (current != null && "desc".equals(currentTag)) {
                        current.desc = text;
                    }
                }
            } else if (event == XmlPullParser.END_TAG) {
                if ("channel".equals(parser.getName())) currentChannelId = null;
                if ("programme".equals(parser.getName())) current = null;
                currentTag = null;
            }
            event = parser.next();
        }
        in.close();

        String bestId = matchChannel(displayNames, channelName, tvgId);
        if (bestId == null) return all;
        List<Programme> programmes = byChannel.get(bestId);
        if (programmes == null) return all;
        long cutoff = System.currentTimeMillis() - 2L * 3600 * 1000;
        for (Programme pr : programmes) {
            if (pr.stop > cutoff) all.add(pr);
        }
        java.util.Collections.sort(all, new java.util.Comparator<Programme>() {
            @Override
            public int compare(Programme a, Programme b) {
                return a.start < b.start ? -1 : (a.start == b.start ? 0 : 1);
            }
        });
        return all;
    }

    /** Casa o canal da lista com o canal do guia: tvg-id exato ou nome parecido. */
    private String matchChannel(Map<String, String> displayNames,
                                String channelName, String tvgId) {
        if (tvgId != null && displayNames.containsKey(tvgId)) return tvgId;
        String wanted = normalize(channelName);
        if (wanted.isEmpty()) return null;
        String best = null;
        int bestScore = 0;
        for (Map.Entry<String, String> e : displayNames.entrySet()) {
            String candidate = normalize(stripCityPrefix(e.getValue()));
            int score = 0;
            if (candidate.equals(wanted)) score = 100;
            else if (candidate.equals(wanted + " hd") || (wanted + " hd").equals(candidate)) score = 90;
            else if (candidate.startsWith(wanted + " ") || wanted.startsWith(candidate + " ")) score = 70;
            else if (candidate.contains(wanted) || wanted.contains(candidate)) score = 50;
            if (score > bestScore) {
                bestScore = score;
                best = e.getKey();
            }
        }
        return bestScore >= 50 ? best : null;
    }

    /** "São Paulo/SP  SBT" -> "SBT" (guias trazem cidade/UF antes do nome). */
    private String stripCityPrefix(String name) {
        if (name == null) return "";
        int slash = name.indexOf('/');
        if (slash > 0 && slash < 24) {
            String rest = name.substring(slash + 1).trim();
            // Remove a UF (2 letras) que vem depois da barra.
            if (rest.length() > 3 && Character.isLetter(rest.charAt(0))
                    && Character.isLetter(rest.charAt(1))
                    && (rest.charAt(2) == ' ' || rest.charAt(2) == '.')) {
                return rest.substring(2).trim();
            }
        }
        return name;
    }

    private String normalize(String s) {
        if (s == null) return "";
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        s = s.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        // Símbolos que as listas colocam no nome (Ⓢ Ⓨ etc.) já saíram acima.
        return s;
    }

    /** "20261213150000 -0300" -> milissegundos. */
    private long parseXmltvTime(String value) {
        if (value == null || value.length() < 14) return 0;
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss Z", Locale.ROOT);
            fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            return fmt.parse(value.trim()).getTime();
        } catch (Exception e) {
            try {
                SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss", Locale.ROOT);
                return fmt.parse(value.substring(0, 14)).getTime();
            } catch (Exception e2) {
                return 0;
            }
        }
    }
}
