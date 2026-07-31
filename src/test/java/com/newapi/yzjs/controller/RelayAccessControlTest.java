package com.newapi.yzjs.controller;

import com.newapi.yzjs.entity.Log;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RelayAccessControlTest {

    @Test
    void enforcesCommaSeparatedTokenModelLimits() {
        assertThat(RelayNewController.isModelAllowedByToken(false, null, "any-model")).isTrue();
        assertThat(RelayNewController.isModelAllowedByToken(true, "deepseek-chat, image-model", "image-model")).isTrue();
        assertThat(RelayNewController.isModelAllowedByToken(true, "*", "video-model")).isTrue();
        assertThat(RelayNewController.isModelAllowedByToken(true, "deepseek-chat", "video-model")).isFalse();
        assertThat(RelayNewController.isModelAllowedByToken(true, "", "deepseek-chat")).isFalse();
        assertThat(RelayNewController.isModelAllowedByToken(true, "deepseek-chat", null)).isFalse();
    }

    @Test
    void exposesMediaTasksOnlyToTheirOwningUser() {
        Log task = new Log();
        task.setUserId(7);

        assertThat(RelayNewController.isTaskOwnedByUser(task, 7L)).isTrue();
        assertThat(RelayNewController.isTaskOwnedByUser(task, 8L)).isFalse();
        assertThat(RelayNewController.isTaskOwnedByUser(null, 7L)).isFalse();
        assertThat(RelayNewController.isTaskOwnedByUser(task, null)).isFalse();
    }
}
