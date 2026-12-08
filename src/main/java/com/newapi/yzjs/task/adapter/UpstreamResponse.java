package com.newapi.yzjs.task.adapter;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpstreamResponse {

    private int statusCode;
    private String body;

    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }

    public JSONObject json() {
        if (!StringUtils.hasText(body)) return null;
        try {
            return JSON.parseObject(body);
        } catch (Exception e) {
            return null;
        }
    }

    public String summary() {
        if (!StringUtils.hasText(body)) return "HTTP " + statusCode;
        String text = body.length() > 500 ? body.substring(0, 500) + "..." : body;
        return "HTTP " + statusCode + " " + text;
    }
}
