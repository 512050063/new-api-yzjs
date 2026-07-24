package com.newapi.yzjs.exception;

import com.newapi.yzjs.common.Result;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    @Test
    void returnsBadRequestForAnInvalidNumericRequestParameter() throws Exception {
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new TimestampController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/timestamps").param("startTime", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @RestController
    static class TimestampController {

        @GetMapping("/timestamps")
        Result<String> timestamps(@RequestParam Long startTime) {
            return Result.ok("ok");
        }
    }
}
