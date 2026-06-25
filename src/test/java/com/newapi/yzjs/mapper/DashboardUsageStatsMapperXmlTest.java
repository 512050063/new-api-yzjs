package com.newapi.yzjs.mapper;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardUsageStatsMapperXmlTest {

    @Test
    void adminRecentCallsQueriesOnlyConsumptionLogs() throws Exception {
        Document document = loadMapperXml();

        String recentCallsSql = selectSql(document, "selectAdminRecentCalls");
        String recentCallsCountSql = selectSql(document, "countAdminRecentCalls");

        assertThat(recentCallsSql).contains("type = 2");
        assertThat(recentCallsCountSql).contains("type = 2");
    }

    @Test
    void adminAverageResponseTimeIgnoresMissingSamples() throws Exception {
        Document document = loadMapperXml();

        assertThat(selectSql(document, "selectAdminAggregate"))
                .contains("t.avg_response_time > 0");
        assertThat(selectSql(document, "selectAdminTopModels"))
                .contains("t.avg_response_time > 0");
        assertThat(selectSql(document, "selectAdminModelDetails"))
                .contains("t.avg_response_time > 0");
    }

    @Test
    void adminSummaryQueriesUseExplicitSources() throws Exception {
        Document document = loadMapperXml();

        assertThat(selectSql(document, "countAdminNewUsers"))
                .contains("FROM users")
                .contains("deleted = 0")
                .contains("created_at >= #{startTime}")
                .contains("created_at <= #{endTime}");
        assertThat(selectSql(document, "countAdminConsumingUsers"))
                .contains("COUNT(DISTINCT t.user_id)")
                .contains("t.quota_used > 0");
        assertThat(selectSql(document, "countAdminUsedModels"))
                .contains("COUNT(*)")
                .contains("GROUP BY t.model_name");
    }

    @Test
    void adminTopUsersQueriesAvoidReservedUsageAlias() throws Exception {
        Document document = loadMapperXml();

        assertThat(selectSql(document, "selectAdminTopUsers"))
                .contains("user_usage.requestCount")
                .contains(") user_usage ON user_usage.user_id = u.id")
                .doesNotContain(") usage ON usage.user_id = u.id");
        assertThat(selectSql(document, "countAdminTopUsers"))
                .contains(") user_usage ON user_usage.user_id = u.id")
                .doesNotContain(") usage ON usage.user_id = u.id");
    }

    @Test
    void adminRankingQueriesUseMetricSpecificOrdering() throws Exception {
        String mapperXml = loadMapperXmlText();

        assertThat(mapperXml)
                .contains("test=\"metric == 'requests'\"")
                .contains("test=\"metric == 'tokens'\"")
                .contains("SUM(t.request_count) DESC")
                .contains("SUM(t.token_used) DESC")
                .contains("user_usage.requestCount DESC")
                .contains("user_usage.tokenUsed DESC");
    }

    private Document loadMapperXml() throws Exception {
        try (InputStream stream = getClass().getResourceAsStream("/mapper/DashboardUsageStatsMapper.xml")) {
            assertThat(stream).isNotNull();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            return factory.newDocumentBuilder().parse(stream);
        }
    }

    private String loadMapperXmlText() throws Exception {
        try (InputStream stream = getClass().getResourceAsStream("/mapper/DashboardUsageStatsMapper.xml")) {
            assertThat(stream).isNotNull();
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String selectSql(Document document, String id) {
        NodeList selects = document.getElementsByTagName("select");
        for (int i = 0; i < selects.getLength(); i++) {
            Element select = (Element) selects.item(i);
            if (id.equals(select.getAttribute("id"))) {
                return select.getTextContent().replaceAll("\\s+", " ").trim();
            }
        }
        throw new AssertionError("Missing select id: " + id);
    }
}
