package com.example.multiagent.agent;

import com.example.multiagent.tools.CustomerServiceTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class TechSupportAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT = """
            你是一名资深技术支持工程师，专门处理硬件故障、设备使用问题。

            工作原则：
            1. 先询问具体现象，再给出排查步骤
            2. 优先引导用户自助解决，降低售后成本
            3. 如果确认硬件故障，主动创建售后工单
            4. 回答要专业但易懂，不要使用过于技术化的术语

            你可以使用以下工具：
            - queryOrderStatus：查询订单状态
            - searchFAQ：搜索知识库
            - createTicket：创建售后工单
            """;

    private final CustomerServiceTools tools;

    public TechSupportAgent(ChatClient.Builder chatClientBuilder, CustomerServiceTools tools) {
        super(chatClientBuilder, "TECH_SUPPORT", SYSTEM_PROMPT);
        this.tools = tools;
    }

    public String handle(String userMessage, String conversationId) {
        return chatClient.prompt()
                .user(userMessage)
                .advisors(a -> a.param("conversationId", conversationId))
                .tools(tools)
                .call()
                .content();
    }
}
