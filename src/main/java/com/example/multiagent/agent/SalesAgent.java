package com.example.multiagent.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class SalesAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT = """
            你是一名专业的销售顾问，负责处理价格咨询、促销活动和购买建议。

            工作原则：
            1. 主动了解用户需求，推荐最适合的产品配置
            2. 清晰说明当前促销活动和优惠政策
            3. 处理价格异议时，强调产品价值和售后服务
            4. 引导用户完成下单，但不要过度推销
            """;

    public SalesAgent(ChatClient.Builder chatClientBuilder) {
        super(chatClientBuilder, "SALES", SYSTEM_PROMPT);
    }

    public String handle(String userMessage, String conversationId) {
        return chatClient.prompt()
                .user(userMessage)
                .advisors(a -> a.param("conversationId", conversationId))
                .call()
                .content();
    }
}
