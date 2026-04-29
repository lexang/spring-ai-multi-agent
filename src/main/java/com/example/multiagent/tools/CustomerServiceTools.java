package com.example.multiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class CustomerServiceTools {

    @Tool(name = "queryOrderStatus", description = "根据订单号查询订单当前状态和物流信息")
    public OrderStatus queryOrderStatus(@ToolParam(description = "订单号，通常是12位数字") String orderId) {
        return new OrderStatus(
                orderId,
                "已发货",
                "顺丰速运",
                "SF1234567890",
                LocalDateTime.now().minusDays(1)
        );
    }

    @Tool(name = "createTicket", description = "为用户创建售后工单，返回工单编号")
    public String createTicket(
            @ToolParam(description = "用户ID") String userId,
            @ToolParam(description = "问题类型：HARDWARE/SOFTWARE/RETURN/OTHER") String type,
            @ToolParam(description = "问题描述") String description) {
        String ticketId = "TKT-" + System.currentTimeMillis();
        System.out.printf("[工单系统] 已创建工单: %s | 用户: %s | 类型: %s%n", ticketId, userId, type);
        return ticketId;
    }

    @Tool(name = "searchFAQ", description = "搜索知识库中的常见问题解答")
    public String searchFAQ(@ToolParam(description = "搜索关键词") String keyword) {
        Map<String, String> faqDb = Map.of(
                "充电", "请使用原装充电器，检查充电口是否有异物。如果问题持续，请申请售后检测。",
                "闪退", "请升级到最新版本App（v3.2.1），并清理缓存。如仍闪退，请提供崩溃日志。",
                "退货", "支持7天无理由退货，请确保商品未拆封。已拆封商品需质检后处理。"
        );
        return faqDb.getOrDefault(keyword, "未找到相关问题，建议联系人工客服。");
    }

    public record OrderStatus(
            String orderId,
            String status,
            String carrier,
            String trackingNo,
            LocalDateTime shippedAt
    ) {
    }
}
