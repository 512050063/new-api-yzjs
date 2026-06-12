
package com.newapi.yzjs.constant;

import java.math.BigDecimal;

public class Constants {

    public static final int ROLE_GUEST = 0;
    public static final int ROLE_COMMON_USER = 1;
    public static final int ROLE_ADMIN_USER = 10;
    public static final int ROLE_ROOT_USER = 100;

    public static final int USER_STATUS_UNKNOWN = 0;
    public static final int USER_STATUS_ENABLED = 1;
    public static final int USER_STATUS_DISABLED = 2;

    public static final int TOKEN_STATUS_UNKNOWN = 0;
    public static final int TOKEN_STATUS_ENABLED = 1;
    public static final int TOKEN_STATUS_DISABLED = 2;
    public static final int TOKEN_STATUS_EXPIRED = 3;
    public static final int TOKEN_STATUS_EXHAUSTED = 4;

    public static final int CHANNEL_STATUS_UNKNOWN = 0;
    public static final int CHANNEL_STATUS_ENABLED = 1;
    public static final int CHANNEL_STATUS_MANUALLY_DISABLED = 2;
    public static final int CHANNEL_STATUS_AUTO_DISABLED = 3;

    public static final int CHANNEL_TYPE_UNKNOWN = 0;
    public static final int CHANNEL_TYPE_OPENAI = 1;
    public static final int CHANNEL_TYPE_MIDJOURNEY = 2;
    public static final int CHANNEL_TYPE_AZURE = 3;
    public static final int CHANNEL_TYPE_OLLAMA = 4;
    public static final int CHANNEL_TYPE_MIDJOURNEY_PLUS = 5;
    public static final int CHANNEL_TYPE_OPENAIMAX = 6;
    public static final int CHANNEL_TYPE_OHMYGPT = 7;
    public static final int CHANNEL_TYPE_CUSTOM = 8;
    public static final int CHANNEL_TYPE_AILS = 9;
    public static final int CHANNEL_TYPE_AIPROXY = 10;
    public static final int CHANNEL_TYPE_PALM = 11;
    public static final int CHANNEL_TYPE_API2GPT = 12;
    public static final int CHANNEL_TYPE_AIGC2D = 13;
    public static final int CHANNEL_TYPE_ANTHROPIC = 14;
    public static final int CHANNEL_TYPE_BAIDU = 15;
    public static final int CHANNEL_TYPE_ZHIPU = 16;
    public static final int CHANNEL_TYPE_ALI = 17;
    public static final int CHANNEL_TYPE_XUNFEI = 18;
    public static final int CHANNEL_TYPE_THREESIXTY = 19;
    public static final int CHANNEL_TYPE_OPENROUTER = 20;
    public static final int CHANNEL_TYPE_AIPROXY_LIBRARY = 21;
    public static final int CHANNEL_TYPE_FASTGPT = 22;
    public static final int CHANNEL_TYPE_TENCENT = 23;
    public static final int CHANNEL_TYPE_GEMINI = 24;
    public static final int CHANNEL_TYPE_MOONSHOT = 25;
    public static final int CHANNEL_TYPE_ZHIPU_V4 = 26;
    public static final int CHANNEL_TYPE_PERPLEXITY = 27;
    public static final int CHANNEL_TYPE_LINGYIWANWU = 31;
    public static final int CHANNEL_TYPE_AWS = 33;
    public static final int CHANNEL_TYPE_COHERE = 34;
    public static final int CHANNEL_TYPE_MINIMAX = 35;
    public static final int CHANNEL_TYPE_SUNOAPI = 36;
    public static final int CHANNEL_TYPE_DIFY = 37;
    public static final int CHANNEL_TYPE_JINA = 38;
    public static final int CHANNEL_TYPE_CLOUDFLARE = 39;
    public static final int CHANNEL_TYPE_SILICONFLOW = 40;
    public static final int CHANNEL_TYPE_VERTEXAI = 41;
    public static final int CHANNEL_TYPE_MISTRAL = 42;
    public static final int CHANNEL_TYPE_DEEPSEEK = 43;
    public static final int CHANNEL_TYPE_MOKAAI = 44;
    public static final int CHANNEL_TYPE_VOLCENGINE = 45;
    public static final int CHANNEL_TYPE_BAIDU_V2 = 46;
    public static final int CHANNEL_TYPE_XINFERENCE = 47;
    public static final int CHANNEL_TYPE_XAI = 48;
    public static final int CHANNEL_TYPE_COZE = 49;
    public static final int CHANNEL_TYPE_KLING = 50;
    public static final int CHANNEL_TYPE_JIMENG = 51;
    public static final int CHANNEL_TYPE_VIDU = 52;
    public static final int CHANNEL_TYPE_SUBMODEL = 53;
    public static final int CHANNEL_TYPE_DOUBAO_VIDEO = 54;
    public static final int CHANNEL_TYPE_SORA = 55;
    public static final int CHANNEL_TYPE_REPLICATE = 56;
    public static final int CHANNEL_TYPE_CODEX = 57;

    public static final int REDEMPTION_STATUS_UNUSED = 1;
    public static final int REDEMPTION_STATUS_USED = 3;
    public static final int REDEMPTION_CODE_STATUS_UNKNOWN = 0;
    public static final int REDEMPTION_CODE_STATUS_ENABLED = 1;
    public static final int REDEMPTION_CODE_STATUS_DISABLED = 2;
    public static final int REDEMPTION_CODE_STATUS_USED = 3;

    public static final String TOP_UP_STATUS_PENDING = "pending";
    public static final String TOP_UP_STATUS_SUCCESS = "success";
    public static final String TOP_UP_STATUS_FAILED = "failed";
    public static final String TOP_UP_STATUS_EXPIRED = "expired";

    public static final String ROOT_USERNAME = "root";
    public static final String ROOT_DEFAULT_PASSWORD = "123456";
    public static final BigDecimal ROOT_DEFAULT_QUOTA = BigDecimal.valueOf(100000000 );
    public static final String REQUEST_ID_KEY = "X-Oneapi-Request-Id";
    public static final long START_TIME = System.currentTimeMillis() / 1000;
    public static final String SYSTEM_NAME = "New API";
    public static final String VERSION = "v0.0.0";

    public static boolean isValidRole(int role) {
        return role == ROLE_GUEST || role == ROLE_COMMON_USER || role == ROLE_ADMIN_USER || role == ROLE_ROOT_USER;
    }

    public static final int LOG_TYPE_UNKNOWN = 0;
    public static final int LOG_TYPE_TOP_UP = 1;
    public static final int LOG_TYPE_CONSUME = 2;
    public static final int LOG_TYPE_MANAGE = 3;
    public static final int LOG_TYPE_SYSTEM = 4;
    public static final int LOG_TYPE_ERROR = 5;
    public static final int LOG_TYPE_REFUND = 6;

    public static final boolean LOG_CONSUME_ENABLED = true;
    public static final boolean DATA_EXPORT_ENABLED = false;

    // Subscription constants
    public static final String SUBSCRIPTION_DURATION_YEAR = "year";
    public static final String SUBSCRIPTION_DURATION_MONTH = "month";
    public static final String SUBSCRIPTION_DURATION_DAY = "day";
    public static final String SUBSCRIPTION_DURATION_HOUR = "hour";
    public static final String SUBSCRIPTION_DURATION_CUSTOM = "custom";

    public static final String SUBSCRIPTION_RESET_NEVER = "never";
    public static final String SUBSCRIPTION_RESET_DAILY = "daily";
    public static final String SUBSCRIPTION_RESET_WEEKLY = "weekly";
    public static final String SUBSCRIPTION_RESET_MONTHLY = "monthly";
    public static final String SUBSCRIPTION_RESET_CUSTOM = "custom";

    public static final String SUBSCRIPTION_STATUS_ACTIVE = "active";
    public static final String SUBSCRIPTION_STATUS_EXPIRED = "expired";
    public static final String SUBSCRIPTION_STATUS_CANCELLED = "cancelled";

    public static final String SUBSCRIPTION_PRE_CONSUME_STATUS_CONSUMED = "consumed";
    public static final String SUBSCRIPTION_PRE_CONSUME_STATUS_REFUNDED = "refunded";

    public static final String SUBSCRIPTION_SOURCE_ORDER = "order";
    public static final String SUBSCRIPTION_SOURCE_ADMIN = "admin";

    // Payment constants
    public static final String PAYMENT_METHOD_STRIPE = "stripe";
    public static final String PAYMENT_METHOD_EPAY = "epay";
    public static final String PAYMENT_METHOD_CREEM = "creem";
    public static final String PAYMENT_METHOD_WAFFO = "waffo";
    public static final String PAYMENT_METHOD_WAFFO_PANCAKE = "waffo_pancake";

    public static final String PAYMENT_PROVIDER_EPAY = "epay";
    public static final String PAYMENT_PROVIDER_STRIPE = "stripe";
    public static final String PAYMENT_PROVIDER_CREEM = "creem";
    public static final String PAYMENT_PROVIDER_WAFFO = "waffo";
    public static final String PAYMENT_PROVIDER_WAFFO_PANCAKE = "waffo_pancake";

    public static final String[] CHANNEL_BASE_URLS = {
            "",
            "https://api.openai.com",
            "https://oa.api2d.net",
            "",
            "http://localhost:11434",
            "https://api.openai-sb.com",
            "https://api.openaimax.com",
            "https://api.ohmygpt.com",
            "",
            "https://api.caipacity.com",
            "https://api.aiproxy.io",
            "",
            "https://api.api2gpt.com",
            "https://api.aigc2d.com",
            "https://api.anthropic.com",
            "https://aip.baidubce.com",
            "https://open.bigmodel.cn",
            "https://dashscope.aliyuncs.com",
            "",
            "https://api.360.cn",
            "https://openrouter.ai/api",
            "https://api.aiproxy.io",
            "https://fastgpt.run/api/openai",
            "https://hunyuan.tencentcloudapi.com",
            "https://generativelanguage.googleapis.com",
            "https://api.moonshot.cn",
            "https://open.bigmodel.cn",
            "https://api.perplexity.ai",
            "",
            "",
            "",
            "https://api.lingyiwanwu.com",
            "",
            "",
            "https://api.cohere.ai",
            "https://api.minimax.chat",
            "",
            "https://api.dify.ai",
            "https://api.jina.ai",
            "https://api.cloudflare.com",
            "https://api.siliconflow.cn",
            "",
            "https://api.mistral.ai",
            "https://api.deepseek.com",
            "https://api.moka.ai",
            "https://ark.cn-beijing.volces.com",
            "https://qianfan.baidubce.com",
            "",
            "https://api.x.ai",
            "https://api.coze.cn",
            "https://api.klingai.com",
            "https://visual.volcengineapi.com",
            "https://api.vidu.cn",
            "https://llm.submodel.ai",
            "https://ark.cn-beijing.volces.com",
            "https://api.openai.com",
            "https://api.replicate.com",
            "https://chatgpt.com"
    };

    // 分页相关常量
    public static final int ITEMS_PER_PAGE = 10;
    public static final int MAX_RECENT_ITEMS = 1000;

    // 配额相关常量
    public static final double QUOTA_PER_UNIT = 500000.0;
    public static final int QUOTA_FOR_NEW_USER = 0;
    public static final int QUOTA_FOR_INVITER = 0;
    public static final int QUOTA_FOR_INVITEE = 0;
    public static final int QUOTA_REMIND_THRESHOLD = 1000;
    public static final int PRE_CONSUMED_QUOTA = 500;

    // 通道相关常量
    public static final double CHANNEL_DISABLE_THRESHOLD = 5.0;
    public static final boolean AUTOMATIC_DISABLE_CHANNEL_ENABLED = false;
    public static final boolean AUTOMATIC_ENABLE_CHANNEL_ENABLED = false;

    // 重试次数
    public static final int RETRY_TIMES = 0;

    // 时间相关常量
    public static final int DATA_EXPORT_INTERVAL = 5;
    public static final String DATA_EXPORT_DEFAULT_TIME = "hour";

    // 主题相关
    public static final String THEME_CLASSIC = "classic";
    public static final String THEME_DEFAULT = "default";

    // 速率限制相关
    public static final int SEARCH_RATE_LIMIT_NUM = 10;
    public static final int SEARCH_RATE_LIMIT_DURATION = 60;
    public static final int UPLOAD_RATE_LIMIT_NUM = 10;
    public static final int UPLOAD_RATE_LIMIT_DURATION = 60;
    public static final int DOWNLOAD_RATE_LIMIT_NUM = 10;
    public static final int DOWNLOAD_RATE_LIMIT_DURATION = 60;

    // 安全设置
    public static final String GEMINI_SAFETY_SETTING = "";
    public static final String COHERE_SAFETY_SETTING = "";

    // 邮件相关
    public static final int SMTP_PORT_DEFAULT = 587;
}
