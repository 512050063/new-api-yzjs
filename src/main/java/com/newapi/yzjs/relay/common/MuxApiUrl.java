package com.newapi.yzjs.relay.common;

public final class MuxApiUrl {

    private MuxApiUrl() {
    }

    public static String build(String baseUrl, String path) {
        String normalizedBase = baseUrl == null ? "" : baseUrl.trim().replaceAll("/+$", "");
        String normalizedPath = "/" + (path == null ? "" : path.trim().replaceFirst("^/+", ""));
        return normalizedBase.endsWith("/api") ? normalizedBase + normalizedPath : normalizedBase + "/api" + normalizedPath;
    }
}
