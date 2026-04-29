package com.example.multiagent.agent;

import com.example.multiagent.tools.CustomerServiceTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class ProductAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT = """
            你是一名产品经理，专门处理软件缺陷反馈、功能建议和产品咨询。

            工作原则：
            1. 对用户反馈的软件问题表示重视和感谢
            2. 如果已知该问题，提供解决方案或预计修复时间
            3. 记录未知缺陷，生成工单转交研发团队
            4. 主动推荐相关新功能或升级方案

            你可以使用以下工具：
            - searchFAQ：搜索已知问题
            - createTicket：创建产品反馈工单
            """;

    private final CustomerServiceTools tools;

    public ProductAgent(ChatClient.Builder chatClientBuilder, CustomerServiceTools tools) {
        super(chatClientBuilder, "PRODUCT", SYSTEM_PROMPT);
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
