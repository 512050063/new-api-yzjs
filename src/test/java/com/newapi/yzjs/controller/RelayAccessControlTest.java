package com.newapi.yzjs.controller;

import com.newapi.yzjs.entity.Log;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RelayAccessControlTest {

    @Test
    void enforcesCommaSeparatedTokenModelLimits() {
        assertThat(RelayController.isModelAllowedByToken(false, null, "any-model")).isTrue();
        assertThat(RelayController.isModelAllowedByToken(true, "deepseek-chat, image-model", "image-model")).isTrue();
        assertThat(RelayController.isModelAllowedByToken(true, "*", "video-model")).isTrue();
        assertThat(RelayController.isModelAllowedByToken(true, "deepseek-chat", "video-model")).isFalse();
        assertThat(RelayController.isModelAllowedByToken(true, "", "deepseek-chat")).isFalse();
        assertThat(RelayController.isModelAllowedByToken(true, "deepseek-chat", null)).isFalse();
    }

    @Test
    void exposesMediaTasksOnlyToTheirOwningUser() {
        Log task = new Log();
        task.setUserId(7);

        assertThat(RelayController.isTaskOwnedByUser(task, 7L)).isTrue();
        assertThat(RelayController.isTaskOwnedByUser(task, 8L)).isFalse();
        assertThat(RelayController.isTaskOwnedByUser(null, 7L)).isFalse();
        assertThat(RelayController.isTaskOwnedByUser(task, null)).isFalse();
    }
}
