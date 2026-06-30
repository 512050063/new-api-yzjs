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
    GEMINI_RELAY(12, "gemini_relay"),
    FILES(13, "files"),
    ASSISTANTS(14, "assistants"),
    THREADS(15, "threads"),
    MESSAGES(16, "messages"),
    RUNS(17, "runs"),
    BATCHES(18, "batches"),
    FINE_TUNING(19, "fine_tuning"),
    UPLOADS(20, "uploads"),
    VECTOR_STORES(21, "vector_stores");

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
