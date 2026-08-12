package com.newapi.yzjs.controller;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class UserControllerRouteTest {

    @Test
    void logoutHasExplicitRouteBeforeDynamicUserIdRouteCanMatchIt() throws Exception {
        String source = Files.readString(
                Path.of("").toAbsolutePath().resolve("src/main/java/com/newapi/yzjs/controller/UserController.java"),
                StandardCharsets.UTF_8
        );

        int logoutRoute = source.indexOf("@GetMapping(\"/logout\")");
        int dynamicUserRoute = source.indexOf("@GetMapping(\"/{id}\")");

        assertThat(logoutRoute).isGreaterThanOrEqualTo(0);
        assertThat(dynamicUserRoute).isGreaterThanOrEqualTo(0);
        assertThat(logoutRoute).isLessThan(dynamicUserRoute);
    }

    @Test
    void deleteCurrentAccountRouteIsDeclaredBeforeDynamicDeleteRoute() throws Exception {
        String source = Files.readString(
                Path.of("").toAbsolutePath().resolve("src/main/java/com/newapi/yzjs/controller/UserController.java"),
                StandardCharsets.UTF_8
        );

        int currentRoute = source.indexOf("@DeleteMapping(\"/current\")");
        int dynamicUserRoute = source.indexOf("@DeleteMapping(\"/{id}\")");

        assertThat(currentRoute).isGreaterThanOrEqualTo(0);
        assertThat(dynamicUserRoute).isGreaterThanOrEqualTo(0);
        assertThat(currentRoute).isLessThan(dynamicUserRoute);
    }

    @Test
    void creationModelsRouteIsDeclaredBeforeDynamicGetRoute() throws Exception {
        String source = Files.readString(
                Path.of("").toAbsolutePath().resolve("src/main/java/com/newapi/yzjs/controller/UserController.java"),
                StandardCharsets.UTF_8
        );

        int creationModelsRoute = source.indexOf("@GetMapping(\"/creation-models\")");
        int dynamicUserRoute = source.indexOf("@GetMapping(\"/{id}\")");

        assertThat(creationModelsRoute).isGreaterThanOrEqualTo(0);
        assertThat(dynamicUserRoute).isGreaterThanOrEqualTo(0);
        assertThat(creationModelsRoute).isLessThan(dynamicUserRoute);
    }
}
