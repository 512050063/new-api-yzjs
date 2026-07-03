package com.newapi.yzjs.controller;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class UsageLogFilterSourceTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void commonLogListEndpointsApplyAllFiltersIncludingTimeRange() throws Exception {
        String controller = read("src/main/java/com/newapi/yzjs/controller/LogController.java");

        assertThat(controller).contains("private LambdaQueryWrapper<Log> buildLogQueryWrapper");
        assertThat(controller).contains("resolveStartTimestamp(logQo)");
        assertThat(controller).contains("resolveEndTimestamp(logQo)");
        assertThat(controller).contains("wrapper.ge(Log::getCreatedAt, startTimestamp)");
        assertThat(controller).contains("wrapper.le(Log::getCreatedAt, endTimestamp)");
        assertThat(controller).contains("wrapper.like(StrUtil.isNotBlank(logQo.getModelName()), Log::getModelName, logQo.getModelName())");
        assertThat(controller).contains("wrapper.eq(StrUtil.isNotBlank(logQo.getRequestId()), Log::getRequestId, logQo.getRequestId())");
        assertThat(controller).contains("wrapper.eq(ObjectUtil.isNotNull(logQo.getChannelId()), Log::getChannelId, logQo.getChannelId())");
    }

    @Test
    void commonLogStatisticsUseFrontendTimestampFieldsAndEndBound() throws Exception {
        String service = read("src/main/java/com/newapi/yzjs/service/impl/LogServiceImpl.java");
        String mapper = read("src/main/resources/mapper/LogMapper.xml");
        String mapperInterface = read("src/main/java/com/newapi/yzjs/mapper/LogMapper.java");

        assertThat(service).contains("Long startTimestamp = resolveStartTimestamp(qo);");
        assertThat(service).contains("Long endTimestamp = resolveEndTimestamp(qo);");
        assertThat(service).contains("BigDecimal usedQuota = logMapper.sumUsedQuota(");
        assertThat(service).contains("logMapper.sumUsedQuota(");
        assertThat(service).contains("startTimestamp,");
        assertThat(service).contains("endTimestamp,");
        assertThat(mapperInterface).contains("BigDecimal sumUsedQuota");
        assertThat(mapper).contains("<select id=\"sumUsedQuota\" resultType=\"java.math.BigDecimal\">");
        assertThat(methodBlock(mapper, "<select id=\"sumUsedQuota\"")).contains("CASE WHEN quota > 0 THEN quota ELSE 0 END");
        assertThat(service).contains("filter(l -> l.getQuota() != null && l.getQuota().compareTo(BigDecimal.ZERO) > 0)");
        assertThat(mapperInterface).contains("@Param(\"endTimestamp\") Long endTimestamp");
        assertThat(mapper).contains("<select id=\"countRpm\"");
        assertThat(methodBlock(mapper, "<select id=\"countRpm\"")).contains("AND created_at &lt;= #{endTimestamp}");
        assertThat(methodBlock(mapper, "<select id=\"sumTpm\"")).contains("AND created_at &lt;= #{endTimestamp}");
        assertThat(mapper).doesNotContain("AND channel = #{channel}");
        assertThat(mapper).contains("AND channel_id = #{channel}");
    }

    private String read(String relativePath) throws Exception {
        return Files.readString(ROOT.resolve(relativePath), StandardCharsets.UTF_8);
    }

    private String methodBlock(String source, String marker) {
        int start = source.indexOf(marker);
        assertThat(start).isGreaterThanOrEqualTo(0);
        int end = source.indexOf("</select>", start);
        assertThat(end).isGreaterThan(start);
        return source.substring(start, end);
    }
}
