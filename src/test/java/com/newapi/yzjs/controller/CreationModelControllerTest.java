package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.vo.CreationModelVo;
import com.newapi.yzjs.entity.vo.PricingVo;
import com.newapi.yzjs.entity.vo.UserVo;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.yzjs.service.IPricingService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.service.impl.CaptchaService;
import com.newapi.yzjs.service.impl.EmailService;
import com.newapi.yzjs.service.impl.EmailVerificationService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreationModelControllerTest {

    @Test
    void returnsPricingTagsWithoutInferringCategoryFromModelNames() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel channel = new Channel();
        channel.setModels("video-image-text-model,text-only-audio-model,chat-image-model,image-video-model,text-multimodal-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(channel));
        when(pricingService.getAllEnabledPricings()).thenReturn(List.of(
                pricing("video-image-text-model", "文本"),
                pricing("text-only-audio-model", "语音"),
                pricing("chat-image-model", "图片"),
                pricing("image-video-model", "视频"),
                pricing("text-multimodal-model", "多模态模型")
        ));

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
        verify(pricingService).getAllEnabledPricings();
        verify(pricingService, never()).getPricingByModelName(anyString());
    }

    @Test
    void skipsUnpricedBlankTagAndUnknownTagModels() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel channel = new Channel();
        channel.setModels("kept-model,unpriced-model,blank-tag-model,whitespace-tag-model,unknown-tag-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(channel));
        when(pricingService.getAllEnabledPricings()).thenReturn(List.of(
                pricing("kept-model", "文本"),
                pricing("blank-tag-model", ""),
                pricing("whitespace-tag-model", "   "),
                pricing("unknown-tag-model", "其它")
        ));

        Result<List<CreationModelVo>> result = controller(channelService, pricingService).getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).extracting(CreationModelVo::getModel)
                .containsExactly("kept-model");
        assertThat(result.getData()).extracting(CreationModelVo::getTagName)
                .containsExactly("文本");
    }

    @Test
    void skipsPaddedSupportedTag() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel channel = new Channel();
        channel.setModels("padded-tag-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(channel));
        when(pricingService.getAllEnabledPricings()).thenReturn(List.of(
                pricing("padded-tag-model", " 文本 ")
        ));

        Result<List<CreationModelVo>> result = controller(channelService, pricingService).getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).isEmpty();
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
        when(pricingService.getAllEnabledPricings()).thenReturn(List.of(
                pricing("shared-video-model", "视频"),
                pricing("shared-text-model", "文本")
        ));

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
        when(pricingService.getAllEnabledPricings()).thenReturn(List.of(
                pricing("healthy-text-model", "文本"),
                pricing("ambiguous-pricing-model", "视频"),
                pricing("ambiguous-pricing-model", "视频"),
                pricing("healthy-image-model", "图片")
        ));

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
        IPricingService pricingService = mock(IPricingService.class);
        when(pricingService.getAllEnabledPricings()).thenReturn(List.of());

        Result<List<CreationModelVo>> result = controller(channelService, pricingService)
                .getCreationModels();

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).isEmpty();
    }

    @Test
    void onlyReturnsModelsReachableByTheCurrentUsersChannelGroup() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel defaultChannel = new Channel();
        defaultChannel.setGroup("default, shared");
        defaultChannel.setModels("default-image-model");
        Channel premiumChannel = new Channel();
        premiumChannel.setGroup("premium");
        premiumChannel.setModels("premium-video-model");
        when(channelService.getEnabledChannels()).thenReturn(List.of(defaultChannel, premiumChannel));
        when(pricingService.getAllEnabledPricings()).thenReturn(List.of(
                pricing("default-image-model", "图片"),
                pricing("premium-video-model", "视频")
        ));

        Result<List<CreationModelVo>> result = controller(channelService, pricingService, "default")
                .getCreationModels();

        assertThat(result.getData()).extracting(CreationModelVo::getModel)
                .containsExactly("default-image-model");
    }

    @Test
    void propagatesUnexpectedBatchPricingFailure() {
        IChannelService channelService = mock(IChannelService.class);
        IPricingService pricingService = mock(IPricingService.class);
        Channel channel = new Channel();
        channel.setModels("healthy-text-model");
        RuntimeException failure = new IllegalStateException("pricing unavailable");
        when(channelService.getEnabledChannels()).thenReturn(List.of(channel));
        when(pricingService.getAllEnabledPricings()).thenThrow(failure);

        assertThatThrownBy(() -> controller(channelService, pricingService).getCreationModels())
                .isSameAs(failure);
    }

    private static PricingVo pricing(String modelName, String tagName) {
        return new PricingVo()
                .setModelName(modelName)
                .setTagName(tagName);
    }

    private static UserController controller(IChannelService channelService, IPricingService pricingService) {
        return controller(channelService, pricingService, "default");
    }

    private static UserController controller(IChannelService channelService, IPricingService pricingService, String group) {
        IUserService userService = mock(IUserService.class);
        when(userService.getCurrentUser()).thenReturn(new UserVo().setGroup(group));
        return new UserController(
                userService,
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
