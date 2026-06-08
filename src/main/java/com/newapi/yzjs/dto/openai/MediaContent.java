package com.newapi.yzjs.dto.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MediaContent {
    @JsonProperty("type")
    private String type;

    @JsonProperty("text")
    private String text;

    @JsonProperty("image_url")
    private Object imageUrl;

    @JsonProperty("input_audio")
    private Object inputAudio;

    @JsonProperty("file")
    private Object file;

    @JsonProperty("video_url")
    private Object videoUrl;
}
