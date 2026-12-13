package com.pedroso.museiptv;

/** Um canal da playlist M3U. */
public class Channel {
    public final String name;
    public final String logoUrl;
    public final String group;
    public final String url;
    /** Identificador estável para favoritos (URL do stream). */
    public final String id;
    /** ID no guia de programação (tvg-id), pode ser vazio. */
    public final String tvgId;
    /** País do canal (tvg-country), ex.: BR. */
    public final String country;

    public Channel(String name, String logoUrl, String group, String url) {
        this(name, logoUrl, group, url, "", "");
    }

    public Channel(String name, String logoUrl, String group, String url,
                   String tvgId, String country) {
        this.name = (name == null || name.trim().isEmpty()) ? "Canal sem nome" : name.trim();
        this.logoUrl = logoUrl == null ? "" : logoUrl.trim();
        this.group = (group == null || group.trim().isEmpty()) ? "Outros" : group.trim();
        this.url = url == null ? "" : url.trim();
        this.id = this.url;
        this.tvgId = tvgId == null ? "" : tvgId.trim();
        this.country = country == null ? "" : country.trim().toUpperCase();
    }

    @Override
    public String toString() {
        return name;
    }
}
