package com.newapi.yzjs.service;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardDataAccuracySourceTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void quotaDataPipelineUsesDecimalQuota() throws Exception {
        String quotaData = read("src/main/java/com/newapi/yzjs/entity/QuotaData.java");
        String quotaDataService = read("src/main/java/com/newapi/yzjs/service/IQuotaDataService.java");
        String quotaDataServiceImpl = read("src/main/java/com/newapi/yzjs/service/impl/QuotaDataServiceImpl.java");
        String recordConsumeLogParams = read("src/main/java/com/newapi/yzjs/entity/dto/RecordConsumeLogParams.java");

        assertThat(quotaData).contains("import java.math.BigDecimal;");
        assertThat(quotaData).contains("private BigDecimal quota;");
        assertThat(quotaDataService).contains("BigDecimal quota");
        assertThat(quotaDataServiceImpl).contains("BigDecimal quota");
        assertThat(recordConsumeLogParams).contains("import java.math.BigDecimal;");
        assertThat(recordConsumeLogParams).contains("private BigDecimal quota;");
    }

    @Test
    void relaySuccessPathRecordsConsumeLogThroughUnifiedEntry() throws Exception {
        String relayController = read("src/main/java/com/newapi/yzjs/controller/RelayController.java");

        assertThat(relayController).contains("recordConsumeLog(logRecord)");
        assertThat(relayController).doesNotContain("logService.save(logRecord);");
    }

    @Test
    void directConsumeQuotaWithLogRecordUsesUnifiedConsumeLogEntry() throws Exception {
        String billingService = read("src/main/java/com/newapi/yzjs/service/impl/BillingServiceImpl.java");
        String consumeQuotaMethod = methodBody(
                billingService,
                "public boolean consumeQuota(Long userId, BigDecimal quota, Log logRecord)"
        );

        assertThat(consumeQuotaMethod).contains("recordConsumeLog(logRecord)");
        assertThat(consumeQuotaMethod).doesNotContain("logMapper.insert(logRecord)");
    }

    @Test
    void quotaDataMigrationKeepsDecimalPrecision() throws Exception {
        String migration = read("sql/alter_quota_data_decimal.sql");

        assertThat(migration).contains("MODIFY COLUMN quota DECIMAL(20,8)");
    }

    @Test
    void adminDashboardAmountUsesUsersUsedQuotaForPlatformTotal() throws Exception {
        String mapper = read("src/main/resources/mapper/DashboardUsageStatsMapper.xml");
        String service = read("src/main/java/com/newapi/yzjs/service/impl/DashboardAdminUsageServiceImpl.java");

        assertThat(mapper).contains("sumAdminUsedQuotaAmount");
        assertThat(mapper).contains("SUM(used_quota)");
        assertThat(mapper).contains("sumAdminRemainingQuotaAmount");
        assertThat(mapper).contains("SUM(quota)");
        assertThat(service).doesNotContain("getOptionValue(\"QuotaPerUnit\")");
        assertThat(service).contains("buildOverviewSummary");
        assertThat(service).contains("amount(mapper.sumAdminUsedQuotaAmount())");
        assertThat(service).contains("summary.put(\"totalBalance\"");
        assertThat(service).contains("buildPeriodSummary");
        assertThat(service).contains("summary.put(\"amountEstimate\", amount)");
        assertThat(service).doesNotContain("quota/used_quota");
    }

    private String read(String relativePath) throws Exception {
        return Files.readString(ROOT.resolve(relativePath), StandardCharsets.UTF_8);
    }

    private String methodBody(String source, String signature) {
        int methodStart = source.indexOf(signature);
        assertThat(methodStart).isGreaterThanOrEqualTo(0);
        int bodyStart = source.indexOf('{', methodStart);
        assertThat(bodyStart).isGreaterThanOrEqualTo(0);

        int depth = 0;
        for (int i = bodyStart; i < source.length(); i++) {
            char ch = source.charAt(i);
            if (ch == '{') {
                depth++;
            } else if (ch == '}') {
                depth--;
                if (depth == 0) {
                    return source.substring(bodyStart, i + 1);
                }
            }
        }
        throw new AssertionError("Method body not found for " + signature);
    }
}
