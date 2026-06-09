
package com.newapi.yzjs.relay.channel;

import com.newapi.yzjs.entity.Channel;

import com.newapi.yzjs.relay.channel.claude.ClaudeAdaptor;
import com.newapi.yzjs.relay.channel.openai.OpenAIAdaptor;
import com.newapi.yzjs.relay.constant.ApiType;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class AdaptorFactory {

    private static final Map ADAPTOR_MAP = new HashMap();

    static {
        // 兼容 OpenAI 格式的渠道
        ADAPTOR_MAP.put(ApiType.OPENAI.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.CUSTOM.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.DEEPSEEK.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.MISTRAL.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.MOONSHOT.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.PERPLEXITY.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.ZHIPU.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.ZHIPU_V4.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.ALI.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.TENCENT.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.BAIDU_V2.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.AWS.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.COHERE.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.MINIMAX.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.DIFY.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.JINA.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.CLOUDFLARE.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.SILICONFLOW.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.VERTEXAI.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.MOKAAI.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.VOLCENGINE.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.XINFERENCE.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.XAI.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.COZE.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.OPENROUTER.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.OPENAIMAX.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.OHMYGPT.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.AILS.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.AIPROXY.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.AIPROXY_LIBRARY.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.FASTGPT.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.API2GPT.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.AIGC2D.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.LINGYIWANWU.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.SORA.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.REPLICATE.getCode(), OpenAIAdaptor.class);
        ADAPTOR_MAP.put(ApiType.CODEX.getCode(), OpenAIAdaptor.class);
        
        // Claude 格式
        ADAPTOR_MAP.put(ApiType.ANTHROPIC.getCode(), ClaudeAdaptor.class);
        
        // Gemini 格式也使用OpenAI适配
        ADAPTOR_MAP.put(ApiType.GEMINI.getCode(), OpenAIAdaptor.class);
    }

    public static ChannelAdaptor getAdaptor(Channel channel) {
        int channelType = channel.getType() != null ? channel.getType() : 1;
        Class adaptorClass = (Class) ADAPTOR_MAP.get(channelType);
        
        if (adaptorClass == null) {
            log.warn("No adaptor found for channel type: {}, using OpenAI adaptor", channelType);
            adaptorClass = OpenAIAdaptor.class;
        }

        try {
            return (ChannelAdaptor) adaptorClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            log.error("Failed to create adaptor instance for type: {}", channelType, e);
            return new OpenAIAdaptor();
        }
    }

    public static void registerAdaptor(int channelType, Class adaptorClass) {
        ADAPTOR_MAP.put(channelType, adaptorClass);
        log.info("Registered adaptor for channel type: {}", channelType);
    }
}
