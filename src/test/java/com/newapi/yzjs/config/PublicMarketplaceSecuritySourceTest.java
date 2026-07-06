package com.newapi.yzjs.config;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PublicMarketplaceSecuritySourceTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void publicMarketplaceReadEndpointsAreWhitelistedWithoutOpeningManagementWrites() throws Exception {
        String securityConfig = Files.readString(
                ROOT.resolve("src/main/java/com/newapi/yzjs/config/SecurityConfig.java"),
                StandardCharsets.UTF_8
        );

        assertThat(securityConfig).contains("\"/api/pricing/list\"");
        assertThat(securityConfig).contains("\"/api/model-params-config/tag/names\"");
        assertThat(securityConfig).contains("\"/api/model-params-config/supplier/names\"");
        assertThat(securityConfig).contains("\"/api/model-params-config/group/names\"");
        assertThat(securityConfig).doesNotContain("\"/api/model-params-config/**\"");
        assertThat(securityConfig).doesNotContain("\"/api/pricing/**\"");
    }
}
