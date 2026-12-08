// Fallback enums used when backend enum API is unavailable
// Generated from backend EnumController.java and enum classes
// Last synced: 2026-06-11

export interface EnumItem {
  code: number
  label: string
}

export const FALLBACK_ENUMS: Record<string, EnumItem[]> = {
  // From ApiType.java (relay/constant/ApiType.java)
  ApiType: [
    { code: 0, label: 'Unknown' },
    { code: 1, label: 'OpenAI' },
    { code: 2, label: 'Midjourney' },
    { code: 3, label: 'Azure' },
    { code: 4, label: 'Ollama' },
    { code: 5, label: 'MidjourneyPlus' },
    { code: 6, label: 'OpenAIMax' },
    { code: 7, label: 'OhMyGPT' },
    { code: 8, label: 'Custom' },
    { code: 9, label: 'AILS' },
    { code: 10, label: 'AIProxy' },
    { code: 11, label: 'PaLM' },
    { code: 12, label: 'API2GPT' },
    { code: 13, label: 'AIGC2D' },
    { code: 14, label: 'Anthropic' },
    { code: 15, label: 'Baidu' },
    { code: 16, label: 'Zhipu' },
    { code: 17, label: 'Ali' },
    { code: 18, label: 'Xunfei' },
    { code: 19, label: '360' },
    { code: 20, label: 'OpenRouter' },
    { code: 21, label: 'AIProxyLibrary' },
    { code: 22, label: 'FastGPT' },
    { code: 23, label: 'Tencent' },
    { code: 24, label: 'Gemini' },
    { code: 25, label: 'Moonshot' },
    { code: 26, label: 'ZhipuV4' },
    { code: 27, label: 'Perplexity' },
    { code: 31, label: 'LingYiWanWu' },
    { code: 33, label: 'AWS' },
    { code: 34, label: 'Cohere' },
    { code: 35, label: 'MiniMax' },
    { code: 36, label: 'SunoAPI' },
    { code: 37, label: 'Dify' },
    { code: 38, label: 'Jina' },
    { code: 39, label: 'Cloudflare' },
    { code: 40, label: 'SiliconFlow' },
    { code: 41, label: 'VertexAI' },
    { code: 42, label: 'Mistral' },
    { code: 43, label: 'DeepSeek' },
    { code: 44, label: 'MokaAI' },
    { code: 45, label: 'VolcEngine' },
    { code: 46, label: 'BaiduV2' },
    { code: 47, label: 'Xinference' },
    { code: 48, label: 'xAI' },
    { code: 49, label: 'Coze' },
    { code: 50, label: 'Kling' },
    { code: 51, label: 'Jimeng' },
    { code: 52, label: 'Vidu' },
    { code: 53, label: 'Submodel' },
    { code: 54, label: 'DoubaoVideo' },
    { code: 55, label: 'Sora' },
    { code: 56, label: 'Replicate' },
    { code: 57, label: 'Codex' },
    { code: 58, label: 'youdao' },
    { code: 59, label: 'Seedance' },
  ],
  // From ChannelStatusEnum.java (entity/enums/ChannelStatusEnum.java)
  ChannelStatus: [
    { code: 1, label: '已启用' },
    { code: 2, label: '已禁用' },
    { code: 3, label: '自动禁用' },
  ],
  // From ModelStatusEnum.java (entity/enums/ModelStatusEnum.java)
  ModelStatus: [
    { code: 1, label: '已启用' },
    { code: 0, label: '已禁用' },
  ],
  // From KeyStatusEnum.java (entity/enums/KeyStatusEnum.java)
  KeyStatus: [
    { code: 1, label: '已启用' },
    { code: 2, label: '已禁用' },
    { code: 3, label: '已过期' },
    { code: 4, label: '已耗尽' },
  ],
  // From UserStatusEnum.java (entity/enums/UserStatusEnum.java)
  UserStatus: [
    { code: 1, label: '已启用' },
    { code: 2, label: '已禁用' },
    { code: 3, label: '待审核' },
  ],
  // From RedemptionStatusEnum.java (entity/enums/RedemptionStatusEnum.java)
  RedemptionStatus: [
    { code: 1, label: '未使用' },
    { code: 2, label: '已使用' },
    { code: 0, label: '已过期' },
  ],
  // From PaymentMethodEnum.java (payment/entity/enums/PaymentMethodEnum.java)
  PaymentMethod: [
    { code: 1, label: '微信' },
    { code: 2, label: '支付宝' },
    { code: 3, label: '银联-云闪付' },
    { code: 4, label: '余额支付' },
    { code: 5, label: '线下转账' },
  ],
  // From PayStatusEnum.java (payment/entity/enums/PayStatusEnum.java)
  PayStatus: [
    { code: 1, label: '待付款' },
    { code: 2, label: '已付款' },
    { code: 3, label: '已取消' },
  ],
  // From OrderTypeEnum.java (payment/entity/enums/OrderTypeEnum.java)
  OrderType: [
    { code: 1, label: 'NORMAL' },
    { code: 2, label: 'VIRTUAL' },
    { code: 3, label: 'E_COUPON' },
  ],
  // From ClientTypeEnum.java (payment/entity/enums/ClientTypeEnum.java)
  ClientType: [
    { code: 1, label: '移动端' },
    { code: 2, label: 'PC端' },
    { code: 3, label: '小程序端' },
    { code: 4, label: '移动应用端' },
    { code: 5, label: '未知' },
  ],
}
