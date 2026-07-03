package com.newapi.yzjs.controller;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class TaskLogControllerSourceTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void taskLogEndpointsQueryLogsTableTaskRecordsInsteadOfReturningEmptyStub() throws Exception {
        String controller = read("src/main/java/com/newapi/yzjs/controller/TaskLogController.java");

        assertThat(controller).contains("private final ILogService logService;");
        assertThat(controller).contains("LambdaQueryWrapper<Log>");
        assertThat(controller).contains("Log::getTaskId");
        assertThat(controller).contains("wrapper.isNotNull(Log::getTaskId)");
        assertThat(controller).contains("wrapper.ne(Log::getTaskId, \"\")");
        assertThat(controller).contains("wrapper.ge(Log::getCreatedAt, startTimestamp)");
        assertThat(controller).contains("wrapper.le(Log::getCreatedAt, endTimestamp)");
        assertThat(controller).contains("wrapper.eq(Log::getUserId, userId.intValue())");
        assertThat(controller).contains("logService.page(logPage, wrapper)");
        assertThat(controller).contains("mapToTaskLogVo");
        assertThat(controller).doesNotContain("setRecords(new ArrayList<>())");
    }

    @Test
    void taskLogVoMapsExistingLogColumnsForFrontendDisplay() throws Exception {
        String controller = read("src/main/java/com/newapi/yzjs/controller/TaskLogController.java");

        assertThat(controller).contains(".setTaskId(log.getTaskId())");
        assertThat(controller).contains(".setUserId(log.getUserId()");
        assertThat(controller).contains(".setUsername(log.getUsername())");
        assertThat(controller).contains(".setChannelId(log.getChannelId()");
        assertThat(controller).contains(".setStartTimestamp(log.getCreatedAt())");
        assertThat(controller).contains(".setCreatedAt(log.getCreatedAt())");
        assertThat(controller).contains("resolveTaskStatus(log)");
    }

    private String read(String relativePath) throws Exception {
        return Files.readString(ROOT.resolve(relativePath), StandardCharsets.UTF_8);
    }
}
