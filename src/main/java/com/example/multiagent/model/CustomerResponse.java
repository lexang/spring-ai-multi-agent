package com.example.multiagent.model;

import java.util.List;

public record CustomerResponse(
        String reply,
        List<String> actions,
        boolean humanHandoff
) {
}
