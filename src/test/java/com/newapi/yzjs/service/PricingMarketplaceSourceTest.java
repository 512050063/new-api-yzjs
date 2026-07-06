package com.newapi.yzjs.service;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PricingMarketplaceSourceTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void publicPricingUsesPricingRowsAsMarketplaceSource() throws Exception {
        String service = Files.readString(
                ROOT.resolve("src/main/java/com/newapi/yzjs/service/impl/PricingServiceImpl.java"),
                StandardCharsets.UTF_8
        );

        assertThat(service).contains("public Page<PricingVo> getPricingPage");
        assertThat(service).contains("LambdaQueryWrapper<Pricing> queryWrapper = buildQueryWrapper(pricingQo)");
        assertThat(service).contains("IPage<Pricing> pricingPage = page(page, queryWrapper)");
        assertThat(service).contains("pricingPage.getRecords().stream().map(this::convertToVo)");
        assertThat(service).doesNotContain("buildPricingListFromEnabledModels");
    }
}
