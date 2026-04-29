package com.example.multiagent.agent;

import com.example.multiagent.model.CustomerResponse;
import com.example.multiagent.model.WorkerResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SummaryAgent {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public SummaryAgent(ChatClient.Builder chatClientBuilder) {
        this.objectMapper = new ObjectMapper();
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        你是一个专业的客服总结专家，负责将多个Agent的处理结果整合为一份给用户的标准回复。

                        输出要求：
                        1. 语气亲切、专业，先致歉（如有问题）再解决
                        2. 合并重复信息，去除内部术语（如工单改为我们已为您登记）
                        3. 如果多个Agent都建议转人工，必须设置 humanHandoff=true
                        4. 输出必须为JSON格式：
                        {
                          "reply": "给用户的最终回复文本",
                          "actions": ["建议用户执行的操作1", "操作2"],
                          "humanHandoff": false
                        }
                        """)
                .build();
    }

    public CustomerResponse summarize(String originalRequest, List<WorkerResult> workerResults) {
        try {
            StringBuilder context = new StringBuilder();
            context.append("【用户原始请求】\n").append(originalRequest).append("\n\n");
            context.append("【各Agent处理结果】\n");
            for (WorkerResult result : workerResults) {
                context.append(String.format("[%s] %s\n\n", result.agentType(), result.content()));
            }

            String responseJson = chatClient.prompt().user(context.toString()).call().content();
            responseJson = cleanupMarkdownCodeBlock(responseJson);
            return objectMapper.readValue(responseJson, CustomerResponse.class);
        } catch (Exception e) {
            String fallback = workerResults.stream()
                    .map(WorkerResult::content)
                    .reduce((a, b) -> a + "\n" + b)
                    .orElse("感谢您的反馈，我们会尽快处理。")
                    .trim();
            return new CustomerResponse(fallback, List.of(), true);
        }
    }

    private String cleanupMarkdownCodeBlock(String content) {
        return content.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
    }
}
