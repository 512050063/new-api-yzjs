package com.newapi.yzjs.task.adapter;

import com.alibaba.fastjson2.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreateResult {

    private String taskId;
    private List<String> taskIds;
    private JSONObject raw;

    public List<String> safeTaskIds() {
        if (taskIds != null && !taskIds.isEmpty()) return taskIds;
        List<String> list = new ArrayList<>();
        if (taskId != null) list.add(taskId);
        return list;
    }
}
