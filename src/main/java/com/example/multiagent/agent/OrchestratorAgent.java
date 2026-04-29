package com.example.multiagent.agent;

import com.example.multiagent.model.TaskPlan;
import com.example.multiagent.model.WorkerResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Component
public class OrchestratorAgent {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor;
    private final TechSupportAgent techSupportAgent;
    private final ProductAgent productAgent;
    private final SalesAgent salesAgent;

    public OrchestratorAgent(ChatClient.Builder chatClientBuilder,
                             TechSupportAgent techSupportAgent,
                             ProductAgent productAgent,
                             SalesAgent salesAgent) {
        this.techSupportAgent = techSupportAgent;
        this.productAgent = productAgent;
        this.salesAgent = salesAgent;
        this.objectMapper = new ObjectMapper();
        this.executor = Executors.newVirtualThreadPerTaskExecutor();
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        你是一个智能调度中心，负责分析用户请求并拆解为子任务。

                        你必须严格按JSON格式输出任务计划，不要有任何额外解释：
                        {
                          "originalRequest": "用户原始请求",
                          "subTasks": [
                            {
                              "id": 1,
                              "description": "子任务描述",
                              "assignedAgent": "TECH_SUPPORT|PRODUCT|SALES",
                              "keywords": ["关键词1", "关键词2"]
                            }
                          ]
                        }

                        调度规则：
                        - 硬件故障、使用问题 → TECH_SUPPORT
                        - 软件Bug、功能建议 → PRODUCT
                        - 价格咨询、购买意向 → SALES
                        - 复杂问题可拆分为多个子任务并行处理
                        """)
                .build();
    }

    public List<WorkerResult> process(String userMessage, String conversationId) {
        try {
            String planJson = chatClient.prompt()
                    .user("请分析以下用户请求并拆解为子任务：\n" + userMessage)
                    .call()
                    .content();

            planJson = cleanupMarkdownCodeBlock(planJson);
            TaskPlan plan = objectMapper.readValue(planJson, TaskPlan.class);
            System.out.printf("[调度中心] 任务拆解完成，共 %d 个子任务%n", plan.subTasks().size());

            List<Future<WorkerResult>> futures = new ArrayList<>();
            for (TaskPlan.SubTask subTask : plan.subTasks()) {
                Future<WorkerResult> future = executor.submit(() -> {
                    System.out.printf("[Worker] %s 开始处理子任务 #%d: %s%n", subTask.assignedAgent(), subTask.id(), subTask.description());
                    long start = System.currentTimeMillis();
                    String result = dispatchToAgent(subTask, userMessage, conversationId);
                    long cost = System.currentTimeMillis() - start;
                    System.out.printf("[Worker] %s 子任务 #%d 完成，耗时 %dms%n", subTask.assignedAgent(), subTask.id(), cost);
                    return new WorkerResult(
                            subTask.id(),
                            subTask.assignedAgent(),
                            result,
                            result.contains("人工") || result.contains("工单")
                    );
                });
                futures.add(future);
            }

            List<WorkerResult> results = new ArrayList<>();
            for (Future<WorkerResult> future : futures) {
                results.add(future.get(45, TimeUnit.SECONDS));
            }
            return results;
        } catch (Exception e) {
            throw new RuntimeException("任务编排失败: " + e.getMessage(), e);
        }
    }

    private String dispatchToAgent(TaskPlan.SubTask subTask, String originalMessage, String conversationId) {
        String context = String.format("【子任务】%s\n【原始用户请求】%s\n请基于以上信息给出专业回复。", subTask.description(), originalMessage);
        return switch (subTask.assignedAgent()) {
            case "TECH_SUPPORT" -> techSupportAgent.handle(context, conversationId + "-tech");
            case "PRODUCT" -> productAgent.handle(context, conversationId + "-prod");
            case "SALES" -> salesAgent.handle(context, conversationId + "-sales");
            default -> "未知Agent类型: " + subTask.assignedAgent();
        };
    }

    private String cleanupMarkdownCodeBlock(String content) {
        return content.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
    }
}
