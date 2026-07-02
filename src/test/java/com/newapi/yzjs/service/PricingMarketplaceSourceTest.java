package com.newapi.yzjs.service;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PricingMarketplaceSourceTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void publicPricingUsesEnabledModelManagementRowsAsMarketplaceSource() throws Exception {
        String service = Files.readString(
                ROOT.resolve("src/main/java/com/newapi/yzjs/service/impl/PricingServiceImpl.java"),
                StandardCharsets.UTF_8
        );

        assertThat(service).contains("buildPricingListFromEnabledModels");
        assertThat(service).contains("List<Model> enabledModels = getEnabledModelMetadata()");
        assertThat(service).contains("if (!enabledModels.isEmpty())");
        assertThat(service).contains("return buildPricingListFromEnabledModels(enabledModels, pricings)");
    }
}
