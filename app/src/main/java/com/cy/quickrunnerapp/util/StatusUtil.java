package com.cy.quickrunnerapp.util;

import java.util.HashMap;
import java.util.Map;

public class StatusUtil {

    private static final Map<String, String> statusMap = new HashMap<>();

    static {
        statusMap.put("pending_payment", "待支付");
        statusMap.put("paid", "待接单");
        statusMap.put("accepted", "待取货");
        statusMap.put("picked_up", "配送中");
        statusMap.put("delivering", "送货中");
        statusMap.put("completed", "已完成");
        statusMap.put("cancelled", "已取消");
        statusMap.put("refunded", "已退款");
    }

    public static String getLocalizedStatus(String status) {
        if (status == null) return "未知状态";
        return statusMap.getOrDefault(status.toLowerCase(), "未知状态");
    }
}
