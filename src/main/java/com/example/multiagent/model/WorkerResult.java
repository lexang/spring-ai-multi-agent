package com.example.multiagent.model;

public record WorkerResult(
        int subTaskId,
        String agentType,
        String content,
        boolean requiresEscalation
) {
}
