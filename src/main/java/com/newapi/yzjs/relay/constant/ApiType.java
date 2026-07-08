package com.newapi.yzjs.relay.constant;

public enum ApiType {
    UNKNOWN(0, "Unknown"),
    OPENAI(1, "OpenAI"),
    MIDJOURNEY(2, "Midjourney"),
    AZURE(3, "Azure"),
    OLLAMA(4, "Ollama"),
    MIDJOURNEY_PLUS(5, "MidjourneyPlus"),
    OPENAIMAX(6, "OpenAIMax"),
    OHMYGPT(7, "OhMyGPT"),
    CUSTOM(8, "Custom"),
    AILS(9, "AILS"),
    AIPROXY(10, "AIProxy"),
    PALM(11, "PaLM"),
    API2GPT(12, "API2GPT"),
    AIGC2D(13, "AIGC2D"),
    ANTHROPIC(14, "Anthropic"),
    BAIDU(15, "Baidu"),
    ZHIPU(16, "Zhipu"),
    ALI(17, "Ali"),
    XUNFEI(18, "Xunfei"),
    THREESIXTY(19, "360"),
    OPENROUTER(20, "OpenRouter"),
    AIPROXY_LIBRARY(21, "AIProxyLibrary"),
    FASTGPT(22, "FastGPT"),
    TENCENT(23, "Tencent"),
    GEMINI(24, "Gemini"),
    MOONSHOT(25, "Moonshot"),
    ZHIPU_V4(26, "ZhipuV4"),
    PERPLEXITY(27, "Perplexity"),
    LINGYIWANWU(31, "LingYiWanWu"),
    AWS(33, "AWS"),
    COHERE(34, "Cohere"),
    MINIMAX(35, "MiniMax"),
    SUNOAPI(36, "SunoAPI"),
    DIFY(37, "Dify"),
    JINA(38, "Jina"),
    CLOUDFLARE(39, "Cloudflare"),
    SILICONFLOW(40, "SiliconFlow"),
    VERTEXAI(41, "VertexAI"),
    MISTRAL(42, "Mistral"),
    DEEPSEEK(43, "DeepSeek"),
    MOKAAI(44, "MokaAI"),
    VOLCENGINE(45, "VolcEngine"),
    BAIDU_V2(46, "BaiduV2"),
    XINFERENCE(47, "Xinference"),
    XAI(48, "xAI"),
    COZE(49, "Coze"),
    KLING(50, "Kling"),
    JIMENG(51, "Jimeng"),
    VIDU(52, "Vidu"),
    SUBMODEL(53, "Submodel"),
    DOUBAO_VIDEO(54, "DoubaoVideo"),
    SORA(55, "Sora"),
    REPLICATE(56, "Replicate"),
    CODEX(57, "Codex"),
    YOUDAO(58, "youdao"),
    SEEDANCE(59, "Seedance"),
    ;

    private final int code;
    private final String name;

    ApiType(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static ApiType fromCode(int code) {
        for (ApiType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
