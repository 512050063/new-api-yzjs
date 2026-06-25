package com.newapi.yzjs.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.SpringVersion;
import org.springframework.data.repository.Repository;

import static org.assertj.core.api.Assertions.assertThat;

class SpringDependencyAlignmentTest {

    @Test
    void springFrameworkAndSpringDataVersionsStayAlignedWithBoot34() {
        assertThat(SpringBootVersion.getVersion()).startsWith("3.4.");
        assertThat(SpringVersion.getVersion()).startsWith("6.2.");
        assertThat(Repository.class.getPackage().getImplementationVersion()).startsWith("3.4.");
    }
}
