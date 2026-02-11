package org.example.controller;

import io.micrometer.core.instrument.*;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

/**
 * 自定义业务指标
 */
@RestController
public class BizController {

    @Resource
    private MeterRegistry meterRegistry;

    private Random random = new Random();

    /**
     * 订单数量
     */
    private Counter orderCount;
    /**
     * 金额统计
     */
    private DistributionSummary amountSum;

    @PostConstruct
    private void init() {
        orderCount = meterRegistry.counter("order_request_count", "order", "order-count");
        amountSum = meterRegistry.summary("order_amount_sum", "orderAmount", "totalOrderAmount");
    }

    @GetMapping("/orderCount")
    public Object orderCount() {
        int amount = random.nextInt(100);
        orderCount.increment(amount);
        return "新订单数量: " + amount;
    }

    @GetMapping("/amountSum")
    public Object amountSum() {
        int amount = 100 + random.nextInt(10);
        amountSum.record(amount);
        return "新订单金额: " + amount;
    }
}
