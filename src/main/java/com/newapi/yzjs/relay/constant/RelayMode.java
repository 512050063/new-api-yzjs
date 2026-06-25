package com.newapi.yzjs.relay.constant;

public enum RelayMode {
    CHAT_COMPLETIONS(1, "chat_completions"),
    COMPLETIONS(2, "completions"),
    EMBEDDINGS(3, "embeddings"),
    IMAGES_GENERATIONS(4, "images_generations"),
    AUDIO_TRANSCRIPTIONS(5, "audio_transcriptions"),
    CLAUDE_MESSAGES(6, "claude_messages"),
    VIDEO_GENERATIONS(7, "video_generations"),
    AUDIO_TRANSLATIONS(8, "audio_translations"),
    IMAGES_EDITS(9, "images_edits"),
    MODERATIONS(10, "moderations"),
    RERANK(11, "rerank"),
    GEMINI_RELAY(12, "gemini_relay");

    private final int code;
    private final String name;

    RelayMode(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
