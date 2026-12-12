package com.pedroso.museiptv;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Interpreta uma playlist M3U / M3U8 no formato:
 *   #EXTINF:-1 tvg-logo="..." tvg-name="..." group-title="...",Nome do canal
 *   https://.../stream.m3u8
 *
 * Entradas cujo endereço não é um stream direto (páginas do YouTube,
 * Twitch, Facebook etc.) são descartadas, porque o player não consegue
 * abri-las — elas apareceriam sempre como "canal indisponível".
 */
public class PlaylistParser {

    private static final Pattern ATTR = Pattern.compile("([a-zA-Z0-9_-]+)=\"([^\"]*)\"");

    public static List<Channel> parse(InputStream in) throws IOException {
        List<Channel> channels = new ArrayList<Channel>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        String line;
        String pendingName = null;
        String pendingLogo = "";
        String pendingGroup = "";
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("#EXTINF")) {
                pendingLogo = "";
                pendingGroup = "";
                pendingName = parseName(line);
                Matcher m = ATTR.matcher(line);
                while (m.find()) {
                    String key = m.group(1);
                    String value = m.group(2);
                    if ("tvg-logo".equals(key)) {
                        pendingLogo = value;
                    } else if ("group-title".equals(key)) {
                        pendingGroup = value;
                    }
                }
            } else if (!line.startsWith("#")) {
                // Linha de endereço do stream, logo após o #EXTINF.
                if (pendingName != null && isPlayableUrl(line)) {
                    channels.add(new Channel(pendingName, pendingLogo,
                            pendingGroup.isEmpty() ? "General" : pendingGroup, line));
                }
                pendingName = null;
                pendingLogo = "";
                pendingGroup = "";
            }
            // Outras linhas começadas com # são ignoradas.
        }
        reader.close();
        return channels;
    }

    /** Nome do canal: texto depois da última vírgula da linha #EXTINF. */
    private static String parseName(String extinf) {
        int comma = extinf.lastIndexOf(',');
        if (comma >= 0 && comma + 1 < extinf.length()) {
            return extinf.substring(comma + 1).trim();
        }
        return "Canal sem nome";
    }

    /** Só aceita endereços de stream direto (http/https). */
    private static boolean isPlayableUrl(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return false;
        }
        String lower = url.toLowerCase();
        // Páginas de vídeo, não streams: o VideoView não abre.
        if (lower.contains("youtube.com") || lower.contains("youtu.be")
                || lower.contains("twitch.tv") || lower.contains("facebook.com")) {
            return false;
        }
        return true;
    }
}
