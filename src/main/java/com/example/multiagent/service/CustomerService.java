package com.example.multiagent.service;

import com.example.multiagent.agent.OrchestratorAgent;
import com.example.multiagent.agent.SummaryAgent;
import com.example.multiagent.model.CustomerResponse;
import com.example.multiagent.model.WorkerResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {

    private final OrchestratorAgent orchestrator;
    private final SummaryAgent summaryAgent;

    public CustomerService(OrchestratorAgent orchestrator, SummaryAgent summaryAgent) {
        this.orchestrator = orchestrator;
        this.summaryAgent = summaryAgent;
    }

    public CustomerResponse handleRequest(String userMessage) {
        String conversationId = UUID.randomUUID().toString();

        System.out.println("\n========== 新请求 ==========");
        System.out.println("对话ID: " + conversationId);
        System.out.println("用户: " + userMessage);

        List<WorkerResult> workerResults = orchestrator.process(userMessage, conversationId);
        CustomerResponse response = summaryAgent.summarize(userMessage, workerResults);

        System.out.println("\n【最终回复】");
        System.out.println(response.reply());
        System.out.println("是否转人工: " + response.humanHandoff());
        System.out.println("==========================\n");

        return response;
    }
}
