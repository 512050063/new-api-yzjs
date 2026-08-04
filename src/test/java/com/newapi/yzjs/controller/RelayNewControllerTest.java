package com.newapi.yzjs.controller;

import com.newapi.yzjs.dto.openai.GeneralOpenAIRequest;
import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.relay.constant.RelayMode;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class RelayNewControllerTest {

    private static java.lang.reflect.Method accessible(Object target, String name, Class<?>... params) throws NoSuchMethodException {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    private static RelayNewController newController() {
        try {
            Constructor<RelayNewController> ctor = RelayNewController.class.getDeclaredConstructor(
                    com.newapi.yzjs.relay.channel.ChannelSelector.class,
                    com.newapi.yzjs.service.IChannelService.class,
                    com.newapi.yzjs.service.IUserService.class,
                    com.newapi.yzjs.service.ITieredBillingService.class,
                    com.newapi.yzjs.service.IBillingService.class,
                    com.newapi.yzjs.service.ILogService.class
            );
            ctor.setAccessible(true);
            return ctor.newInstance(null, null, null, null, null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void parseImageSizeDims_AllFormats() throws Exception {
        RelayNewController ctl = newController();
        Method m = accessible(ctl, "parseImageSizeDims", String.class);

        assertThat((int[]) m.invoke(ctl, "1024x1024")).containsExactly(1024, 1024);
        assertThat((int[]) m.invoke(ctl, "512X512")).containsExactly(512, 512);
        assertThat((int[]) m.invoke(ctl, "1792×1024")).containsExactly(1792, 1024);
        assertThat((int[]) m.invoke(ctl, "256*256")).containsExactly(256, 256);
    }

    @Test
    void parseImageSizeDims_Invalid() throws Exception {
        RelayNewController ctl = newController();
        Method m = accessible(ctl, "parseImageSizeDims", String.class);

        assertThat((int[]) m.invoke(ctl, (String) null)).containsExactly(0, 0);
        assertThat((int[]) m.invoke(ctl, "")).containsExactly(0, 0);
        assertThat((int[]) m.invoke(ctl, "abc")).containsExactly(0, 0);
        assertThat((int[]) m.invoke(ctl, "0x0")).containsExactly(0, 0);
        assertThat((int[]) m.invoke(ctl, "1024x-1")).containsExactly(0, 0);
        assertThat((int[]) m.invoke(ctl, "1x2x3")).containsExactly(0, 0);
    }

    @Test
    void parseImagesBillingParams_ValidAndInvalid() {
        RelayNewController ctl = newController();

        Object[] r1 = ctl.parseImagesBillingParams("{\"n\":3,\"size\":\"512x512\"}");
        assertThat(r1[0]).isEqualTo(3L);
        assertThat(r1[1]).isEqualTo("512x512");

        Object[] r2 = ctl.parseImagesBillingParams("{}");
        assertThat(r2).containsExactly(null, null);

        Object[] r3 = ctl.parseImagesBillingParams("not json");
        assertThat(r3).containsExactly(null, null);
    }

    @Test
    void isVisionImageMode_Various() throws Exception {
        RelayNewController ctl = newController();
        Method m = accessible(ctl, "isVisionImageMode", RelayMode.class);

        assertThat((Boolean) m.invoke(ctl, RelayMode.IMAGES_GENERATIONS)).isTrue();
        assertThat((Boolean) m.invoke(ctl, RelayMode.IMAGES_EDITS)).isTrue();
        assertThat((Boolean) m.invoke(ctl, RelayMode.GEMINI_PREDICT)).isTrue();
        assertThat((Boolean) m.invoke(ctl, RelayMode.CHAT_COMPLETIONS)).isFalse();
        assertThat((Boolean) m.invoke(ctl, RelayMode.VIDEO_GENERATIONS)).isFalse();
        assertThat((Boolean) m.invoke(ctl, (RelayMode) null)).isFalse();
    }

    @Test
    void buildPreEstimateContext_VisionImage_WithNAndSize() throws Exception {
        RelayNewController ctl = newController();
        Method m = accessible(ctl, "buildPreEstimateContext", Usage.class, ModelCategoryEnum.class, GeneralOpenAIRequest.class);

        GeneralOpenAIRequest req = new GeneralOpenAIRequest();
        req.setN(2);
        req.setSize("1024x1024");
        req.setMaxTokens(null);

        Usage usage = new Usage();
        usage.setPromptTokens(100);
        usage.setCompletionTokens(50);

        PricingContext ctx = (PricingContext) m.invoke(ctl, usage, ModelCategoryEnum.VISION_IMAGE, req);
        assertThat(ctx.getOutputImageCount()).isEqualTo(2L);
        assertThat(ctx.getImageWidth()).isEqualTo(1024);
        assertThat(ctx.getImageHeight()).isEqualTo(1024);

        GeneralOpenAIRequest req2 = new GeneralOpenAIRequest();
        req2.setSize("1024x1024");
        req2.setMaxTokens(null);
        PricingContext ctx2 = (PricingContext) m.invoke(ctl, usage, ModelCategoryEnum.VISION_IMAGE, req2);
        assertThat(ctx2.getOutputImageCount()).isEqualTo(1L);

        PricingContext ctx3 = (PricingContext) m.invoke(ctl, usage, ModelCategoryEnum.TEXT, req);
        assertThat(ctx3.getOutputImageCount()).isNull();

        PricingContext ctx4 = (PricingContext) m.invoke(ctl, usage, ModelCategoryEnum.VISION_IMAGE, (GeneralOpenAIRequest) null);
        assertThat(ctx4).isNotNull();
    }

    @Test
    void buildPreEstimateContext_VisionImage_InvalidSize_NoException() throws Exception {
        RelayNewController ctl = newController();
        Method m = accessible(ctl, "buildPreEstimateContext", Usage.class, ModelCategoryEnum.class, GeneralOpenAIRequest.class);

        Usage usage = new Usage();
        usage.setPromptTokens(100);
        usage.setCompletionTokens(50);

        GeneralOpenAIRequest req1 = new GeneralOpenAIRequest();
        req1.setN(2);
        req1.setSize("abc");
        PricingContext ctx1 = (PricingContext) m.invoke(ctl, usage, ModelCategoryEnum.VISION_IMAGE, req1);
        assertThat(ctx1.getImageWidth()).isEqualTo(0);
        assertThat(ctx1.getImageHeight()).isEqualTo(0);

        GeneralOpenAIRequest req2 = new GeneralOpenAIRequest();
        req2.setN(2);
        req2.setSize("0x0");
        PricingContext ctx2 = (PricingContext) m.invoke(ctl, usage, ModelCategoryEnum.VISION_IMAGE, req2);
        assertThat(ctx2.getImageWidth()).isEqualTo(0);
        assertThat(ctx2.getImageHeight()).isEqualTo(0);

        GeneralOpenAIRequest req3 = new GeneralOpenAIRequest();
        req3.setN(2);
        req3.setSize("1024x-1");
        PricingContext ctx3 = (PricingContext) m.invoke(ctl, usage, ModelCategoryEnum.VISION_IMAGE, req3);
        assertThat(ctx3.getImageWidth()).isEqualTo(0);
        assertThat(ctx3.getImageHeight()).isEqualTo(0);
    }
}
