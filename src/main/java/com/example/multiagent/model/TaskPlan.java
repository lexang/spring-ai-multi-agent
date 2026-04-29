package com.example.multiagent.model;

import java.util.List;

public record TaskPlan(
        String originalRequest,
        List<SubTask> subTasks
) {
    public record SubTask(
            int id,
            String description,
            String assignedAgent,
            List<String> keywords
    ) {
    }
}
