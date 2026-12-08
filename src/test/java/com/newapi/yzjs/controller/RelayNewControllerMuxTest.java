package com.newapi.yzjs.controller;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.newapi.yzjs.relay.channel.ChannelRuntimeStateManager;
import com.newapi.yzjs.relay.channel.ChannelSelector;
import com.newapi.yzjs.relay.constant.RelayMode;
import com.newapi.yzjs.service.IBillingService;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.ITieredBillingService;
import com.newapi.yzjs.service.IUserService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RelayNewControllerMuxTest {

    private RelayNewController newController() {
        return new RelayNewController(
                mock(ChannelSelector.class),
                mock(ChannelRuntimeStateManager.class),
                mock(IChannelService.class),
                mock(IUserService.class),
                mock(ITieredBillingService.class),
                mock(IBillingService.class),
                mock(ILogService.class),
                mock(com.newapi.yzjs.service.ITaskPluginService.class),
                java.util.Collections.emptyList(),
                mock(com.newapi.yzjs.task.adapter.MediaParamsNormalizer.class)
        );

    }

    @Test
    void rawPassthroughMode_includesAllVideoAndMuxRelayModes() {
        RelayNewController controller = newController();

        assertThat(controller.isRawPassthroughMode(RelayMode.MUX_CREATE)).isTrue();
        assertThat(controller.isRawPassthroughMode(RelayMode.KLING)).isTrue();
        assertThat(controller.isRawPassthroughMode(RelayMode.JIMENG)).isTrue();
        assertThat(controller.isRawPassthroughMode(RelayMode.VIDEO_GENERATIONS)).isTrue();
        assertThat(controller.isRawPassthroughMode(RelayMode.VIDEOS_GENERATIONS_PLURAL)).isTrue();
        assertThat(controller.isRawPassthroughMode(RelayMode.VIDEOS)).isTrue();

        assertThat(controller.isRawPassthroughMode(RelayMode.CHAT_COMPLETIONS)).isFalse();
        assertThat(controller.isRawPassthroughMode(RelayMode.COMPLETIONS)).isFalse();
        assertThat(controller.isRawPassthroughMode(RelayMode.EMBEDDINGS)).isFalse();
        assertThat(controller.isRawPassthroughMode(RelayMode.IMAGES_GENERATIONS)).isFalse();
        assertThat(controller.isRawPassthroughMode(RelayMode.AUDIO_SPEECH)).isFalse();
        assertThat(controller.isRawPassthroughMode(null)).isFalse();
    }

    @Test
    void extractStringField_readsTopLevelModel_fromMuxJson() {
        RelayNewController controller = newController();
        String json = "{\"model\":\"doubao-seedance-2-0-mini-260615\",\"request_id\":\"tea-ad-00771\",\"duration\":4}";

        assertThat(controller.extractStringField(json, "model")).isEqualTo("doubao-seedance-2-0-mini-260615");
        assertThat(controller.extractStringField(json, "request_id")).isEqualTo("tea-ad-00771");
        assertThat(controller.extractStringField(json, "nonexistent")).isNull();
        assertThat(controller.extractStringField(null, "model")).isNull();
        assertThat(controller.extractStringField("", "model")).isNull();
        assertThat(controller.extractStringField("invalid json{", "model")).isNull();
    }

    @Test
    void extractBooleanField_readsStreamFlag_fromMuxJson() {
        RelayNewController controller = newController();

        assertThat(controller.extractBooleanField("{\"stream\":true}", "stream")).isEqualTo(Boolean.TRUE);
        assertThat(controller.extractBooleanField("{\"stream\":false}", "stream")).isEqualTo(Boolean.FALSE);
        assertThat(controller.extractBooleanField("{\"stream\":\"true\"}", "stream")).isEqualTo(Boolean.TRUE);
        assertThat(controller.extractBooleanField("{}", "stream")).isNull();
        assertThat(controller.extractBooleanField(null, "stream")).isNull();
        assertThat(controller.extractBooleanField("not json", "stream")).isNull();
    }

    @Test
    void parseMuxBillingParams_extractsDurationAndResolution() {
        RelayNewController controller = newController();
        String muxJson = "{\"request_id\":\"tea-ad-00771\",\"duration\":4,\"resolution\":\"480p\",\"model\":\"doubao-seedance-2-0-mini-260615\"}";

        Object[] params = controller.parseMuxBillingParams(muxJson);
        assertThat(params[0]).isInstanceOf(Long.class).isEqualTo(4L);
        assertThat(params[1]).isInstanceOf(String.class).isEqualTo("480p");

        Object[] nullParams = controller.parseMuxBillingParams(null);
        assertThat(nullParams[0]).isNull();
        assertThat(nullParams[1]).isNull();

        Object[] missingParams = controller.parseMuxBillingParams("{\"model\":\"x\"}");
        assertThat(missingParams[0]).isNull();
        assertThat(missingParams[1]).isNull();
    }

    @Test
    void fullMuxExampleJson_modelNameExtractedAndBillingParamsIntact() {
        RelayNewController controller = newController();
        String fullJson = "{" +
            "\"request_id\":\"tea-ad-00771\"," +
            "\"callback_url\":\"\"," +
            "\"content\":[" +
                "{\"text\":\"第一人称视角...\",\"type\":\"text\"}," +
                "{\"image_url\":{\"url\":\"https://example.com/apple.jpg\"},\"role\":\"reference_image\",\"type\":\"image_url\"}," +
                "{\"image_url\":{\"url\":\"https://example.com/tea.jpg\"},\"role\":\"reference_image\",\"type\":\"image_url\"}," +
                "{\"video_url\":{\"url\":\"https://example.com/first-person-reference.mp4\"},\"role\":\"reference_video\",\"type\":\"video_url\"}," +
                "{\"audio_url\":{\"url\":\"https://example.com/bgm.mp3\"},\"role\":\"reference_audio\",\"type\":\"audio_url\"}" +
            "]," +
            "\"duration\":4," +
            "\"generate_audio\":true," +
            "\"model\":\"doubao-seedance-2-0-mini-260615\"," +
            "\"ratio\":\"16:9\"," +
            "\"resolution\":\"480p\"," +
            "\"return_last_frame\":true" +
        "}";

        assertThat(controller.extractStringField(fullJson, "model")).isEqualTo("doubao-seedance-2-0-mini-260615");
        assertThat(controller.extractStringField(fullJson, "request_id")).isEqualTo("tea-ad-00771");
        assertThat(controller.extractStringField(fullJson, "callback_url")).isEqualTo("");
        assertThat(controller.extractStringField(fullJson, "ratio")).isEqualTo("16:9");
        assertThat(controller.extractBooleanField(fullJson, "generate_audio")).isEqualTo(Boolean.TRUE);
        assertThat(controller.extractBooleanField(fullJson, "return_last_frame")).isEqualTo(Boolean.TRUE);

        Object[] params = controller.parseMuxBillingParams(fullJson);
        assertThat(params[0]).isEqualTo(4L);
        assertThat(params[1]).isEqualTo("480p");

        assertThat(JSONUtil.parseObj(fullJson).getJSONArray("content").size()).isEqualTo(5);

        JSONObject obj = JSONUtil.parseObj(fullJson);
        obj.set("model", "upstream-model-name");
        String modified = obj.toString();

        assertThat(JSONUtil.parseObj(modified).getJSONArray("content").size()).isEqualTo(5);
        assertThat(JSONUtil.parseObj(modified).getStr("ratio")).isEqualTo("16:9");
        assertThat(JSONUtil.parseObj(modified).getBool("generate_audio")).isTrue();
        assertThat(JSONUtil.parseObj(modified).getStr("model")).isEqualTo("upstream-model-name");
    }
}
