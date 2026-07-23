package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.vo.CreationModelVo;
import com.newapi.yzjs.entity.vo.PricingVo;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.yzjs.service.IPricingService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.service.impl.CaptchaService;
import com.newapi.yzjs.service.impl.EmailService;
import com.newapi.yzjs.service.impl.EmailVerificationService;
import org.apache.ibatis.exceptions.TooManyResultsException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CreationModelControllerTest {

    @Test
    void returnsPricingTagsWithoutInferringCategoryFromModelNames() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel channel = new Channel();
        channel.setModels("video-image-text-model,text-only-audio-model,chat-image-model,image-video-model,text-multimodal-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(channel));
        when(pricingService.getPricingByModelName("video-image-text-model"))
                .thenReturn(new PricingVo().setTagName("文本"));
        when(pricingService.getPricingByModelName("text-only-audio-model"))
                .thenReturn(new PricingVo().setTagName("语音"));
        when(pricingService.getPricingByModelName("chat-image-model"))
                .thenReturn(new PricingVo().setTagName("图片"));
        when(pricingService.getPricingByModelName("image-video-model"))
                .thenReturn(new PricingVo().setTagName("视频"));
        when(pricingService.getPricingByModelName("text-multimodal-model"))
                .thenReturn(new PricingVo().setTagName("多模态模型"));

        Result<List<CreationModelVo>> result = controller(channelService, pricingService).getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData())
                .extracting(CreationModelVo::getModel, CreationModelVo::getTagName)
                .containsExactly(
                        tuple("video-image-text-model", "文本"),
                        tuple("text-only-audio-model", "语音"),
                        tuple("chat-image-model", "图片"),
                        tuple("image-video-model", "视频"),
                        tuple("text-multimodal-model", "多模态模型")
                );
        assertThat(result.getData().get(0).getSupportedEndpointTypes())
                .containsExactly("chat/completions");
        assertThat(result.getData().get(1).getSupportedEndpointTypes()).isEmpty();
        assertThat(result.getData().get(2).getSupportedEndpointTypes())
                .containsExactly("images/generations");
        assertThat(result.getData().get(3).getSupportedEndpointTypes()).isEmpty();
        assertThat(result.getData().get(4).getSupportedEndpointTypes())
                .containsExactly("chat/completions");
    }

    @Test
    void skipsUnpricedBlankTagAndUnknownTagModels() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel channel = new Channel();
        channel.setModels("kept-model,unpriced-model,blank-tag-model,whitespace-tag-model,unknown-tag-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(channel));
        when(pricingService.getPricingByModelName("kept-model"))
                .thenReturn(new PricingVo().setTagName("文本"));
        when(pricingService.getPricingByModelName("unpriced-model")).thenReturn(null);
        when(pricingService.getPricingByModelName("blank-tag-model"))
                .thenReturn(new PricingVo().setTagName(""));
        when(pricingService.getPricingByModelName("whitespace-tag-model"))
                .thenReturn(new PricingVo().setTagName("   "));
        when(pricingService.getPricingByModelName("unknown-tag-model"))
                .thenReturn(new PricingVo().setTagName("其它"));

        Result<List<CreationModelVo>> result = controller(channelService, pricingService).getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).extracting(CreationModelVo::getModel)
                .containsExactly("kept-model");
        assertThat(result.getData()).extracting(CreationModelVo::getTagName)
                .containsExactly("文本");
    }

    @Test
    void deduplicatesModelsAndDoesNotUseMuxHostAsTheCategory() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel regular = new Channel();
        regular.setModels("shared-video-model");
        Channel mux = new Channel();
        mux.setBaseUrl("https://www.muxtech.cc");
        mux.setModels("shared-video-model,shared-text-model,shared-video-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(regular, mux));
        when(pricingService.getPricingByModelName("shared-video-model"))
                .thenReturn(new PricingVo().setTagName("视频"));
        when(pricingService.getPricingByModelName("shared-text-model"))
                .thenReturn(new PricingVo().setTagName("文本"));

        Result<List<CreationModelVo>> result = controller(channelService, pricingService).getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).extracting(CreationModelVo::getModel)
                .containsExactly("shared-video-model", "shared-text-model");
        assertThat(result.getData()).extracting(CreationModelVo::getTagName)
                .containsExactly("视频", "文本");
        assertThat(result.getData().get(0).getSupportedEndpointTypes())
                .containsExactly("contents/generations/tasks");
        assertThat(result.getData().get(1).getSupportedEndpointTypes())
                .containsExactly("chat/completions");
    }

    @Test
    void skipsOneAmbiguousPricingLookupWithoutFailingTheWholeResponse() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel channel = new Channel();
        channel.setModels("healthy-text-model,ambiguous-pricing-model,healthy-image-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(channel));
        when(pricingService.getPricingByModelName("healthy-text-model"))
                .thenReturn(new PricingVo().setTagName("文本"));
        when(pricingService.getPricingByModelName("ambiguous-pricing-model"))
                .thenThrow(new TooManyResultsException("ambiguous pricing lookup"));
        when(pricingService.getPricingByModelName("healthy-image-model"))
                .thenReturn(new PricingVo().setTagName("图片"));

        Result<List<CreationModelVo>> result = controller(channelService, pricingService).getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData())
                .extracting(CreationModelVo::getModel, CreationModelVo::getTagName)
                .containsExactly(
                        tuple("healthy-text-model", "文本"),
                        tuple("healthy-image-model", "图片")
                );
    }

    @Test
    void returnsNoModelsWhenNoEnabledChannelDeclaresModels() {
        IChannelService channelService = mock(IChannelService.class);
        Channel nullModels = new Channel();
        Channel blankModels = new Channel();
        blankModels.setModels("   ");
        Channel commaOnlyModels = new Channel();
        commaOnlyModels.setModels(" , , ");
        when(channelService.getEnabledChannels())
                .thenReturn(List.of(nullModels, blankModels, commaOnlyModels));

        Result<List<CreationModelVo>> result = controller(channelService, mock(IPricingService.class))
                .getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).isEmpty();
    }

    private static UserController controller(IChannelService channelService, IPricingService pricingService) {
        return new UserController(
                mock(IUserService.class),
                mock(ILogService.class),
                mock(IOptionService.class),
                channelService,
                mock(CaptchaService.class),
                mock(EmailVerificationService.class),
                mock(EmailService.class),
                pricingService
        );
    }
}
