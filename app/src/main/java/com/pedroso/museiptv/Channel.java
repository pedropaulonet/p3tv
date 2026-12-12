package com.pedroso.museiptv;

/** Um canal da playlist M3U. */
public class Channel {
    public final String name;
    public final String logoUrl;
    public final String group;
    public final String url;
    /** Identificador estável para favoritos (URL do stream). */
    public final String id;

    public Channel(String name, String logoUrl, String group, String url) {
        this.name = (name == null || name.trim().isEmpty()) ? "Canal sem nome" : name.trim();
        this.logoUrl = logoUrl == null ? "" : logoUrl.trim();
        this.group = (group == null || group.trim().isEmpty()) ? "Outros" : group.trim();
        this.url = url == null ? "" : url.trim();
        this.id = this.url;
    }

    @Override
    public String toString() {
        return name;
    }
}
