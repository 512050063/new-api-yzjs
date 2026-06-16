
package com.newapi.yzjs.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "newapi")
public class Config {

    private String systemName = "YZJS API";

    private String footer = "";

    private String logo = "";

    private String topUpLink = "";

    private String theme = "classic";

    private Double quotaPerUnit = 500000.0;

    private Boolean displayInCurrencyEnabled = true;

    private Boolean displayTokenStatEnabled = true;

    private Boolean drawingEnabled = true;

    private Boolean taskEnabled = true;

    private Boolean dataExportEnabled = true;

    private Integer dataExportInterval = 5;

    private String dataExportDefaultTime = "hour";

    private Boolean defaultCollapseSidebar = false;

    private String sessionSecret;

    private String cryptoSecret;

    private Integer itemsPerPage = 10;

    private Integer maxRecentItems = 1000;

    private Boolean passwordLoginEnabled = true;

    private Boolean passwordRegisterEnabled = true;

    private Boolean emailVerificationEnabled = false;

    private Boolean gitHubOAuthEnabled = false;

    private Boolean linuxDOOAuthEnabled = false;

    private Boolean weChatAuthEnabled = false;

    private Boolean telegramOAuthEnabled = false;

    private Boolean turnstileCheckEnabled = false;

    private Boolean registerEnabled = true;

    private Boolean emailDomainRestrictionEnabled = false;

    private Boolean emailAliasRestrictionEnabled = false;

    private List<String> emailDomainWhitelist = new ArrayList<>();

    private List<String> emailLoginAuthServerList = new ArrayList<>();

    private Boolean debugEnabled = false;

    private Boolean memoryCacheEnabled = true;

    private Boolean logConsumeEnabled = true;

    private Boolean tlsInsecureSkipVerify = false;

    private String smtpServer = "smtp.qiye.aliyun.com";

    private Integer smtpPort = 465;

    private Boolean smtpSslEnabled = true;

    private Boolean smtpForceAuthLogin = false;

    private String smtpProvider = "aliyun";

    private Integer smtpRetries = 2;

    private Long smtpRetryDelayMs = 1000L;

    private String smtpAccount = "";

    private String smtpFrom = "";

    private String smtpToken = "";

    private String gitHubClientId = "";

    private String gitHubClientSecret = "";

    private String linuxDOClientId = "";

    private String linuxDOClientSecret = "";

    private Integer linuxDOMinimumTrustLevel = 0;

    private String weChatServerAddress = "";

    private String weChatServerToken = "";

    private String weChatAccountQrcodeImageUrl = "";

    private String turnstileSiteKey = "";

    private String turnstileSecretKey = "";

    private String telegramBotToken = "";

    private String telegramBotName = "";

    private Integer quotaForNewUser = 0;

    private Integer quotaForInviter = 0;

    private Integer quotaForInvitee = 0;

    private Double channelDisableThreshold = 5.0;

    private Boolean automaticDisableChannelEnabled = false;

    private Boolean automaticEnableChannelEnabled = false;

    private Integer quotaRemindThreshold = 1000;

    private Integer preConsumedQuota = 500;

    private Integer retryTimes = 0;

    private Boolean isMasterNode = true;

    private String nodeName = "";

    private Integer requestInterval = 0;

    private Integer syncFrequency = 60;

    private Boolean batchUpdateEnabled = false;

    private Integer batchUpdateInterval = 10;

    private Integer relayTimeout = 120;

    private Integer relayMaxIdleConns = 100;

    private Integer relayMaxIdleConnsPerHost = 10;

    private String geminiSafetySetting = "";

    private String cohereSafetySetting = "";

    private Integer fileUploadPermission = 0;

    private Integer fileDownloadPermission = 0;

    private Integer imageUploadPermission = 0;

    private Integer imageDownloadPermission = 0;

    private Boolean globalApiRateLimitEnable = false;

    private Integer globalApiRateLimitNum = 100;

    private Long globalApiRateLimitDuration = 60L;

    private Boolean globalWebRateLimitEnable = false;

    private Integer globalWebRateLimitNum = 100;

    private Long globalWebRateLimitDuration = 60L;

    private Boolean criticalRateLimitEnable = true;

    private Integer criticalRateLimitNum = 20;

    private Long criticalRateLimitDuration = 1200L;

    private Integer uploadRateLimitNum = 10;

    private Long uploadRateLimitDuration = 60L;

    private Integer downloadRateLimitNum = 10;

    private Long downloadRateLimitDuration = 60L;

    private Boolean searchRateLimitEnable = true;

    private Integer searchRateLimitNum = 10;

    private Long searchRateLimitDuration = 60L;

    private Jwt jwt = new Jwt();

    @Data
    public static class Jwt {
        private String secret = "newapi-jwt-secret";
        private Long expiration = 86400L;
    }
}
