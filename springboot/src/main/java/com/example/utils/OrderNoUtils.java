package com.example.utils;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

// 生成订单号和交易单号的工具类
public class OrderNoUtils {

    // 日期时间格式：年月日时分秒（如20250721173045）
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    // 随机数生成器
    private static final Random RANDOM = ThreadLocalRandom.current();

    /**
     * 生成订单号（orderNo）
     * 规则：业务前缀 + 时间戳 + 随机数（确保唯一性）
     */
    public static String generateOrderNo() {
        // 业务前缀（如ORD表示普通订单，可根据业务调整）
        String prefix = "ORD";
        // 当前时间戳（年月日时分秒）
        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        // 3位随机数（000-999）
        int randomNum = RANDOM.nextInt(1000);
        // 拼接订单号（补全3位随机数，不足补0）
        return String.format("%s%s%03d", prefix, timestamp, randomNum);
    }

    /**
     * 生成交易单号（tradeNo）
     * 规则：支付渠道标识 + 时间戳 + 随机长整数（适应支付系统要求）
     */
    public static String generateTradeNo() {
        // 支付渠道标识（如PAY表示统一支付，ALI表示支付宝，WX表示微信）
        String channel = "PAY";
        // 当前时间戳（精确到毫秒，转为数字）
        long millis = System.currentTimeMillis();
        // 6位随机数（000000-999999）
        int randomNum = RANDOM.nextInt(1000000);
        // 拼接交易单号
        return String.format("%s%s%06d", channel, millis, randomNum);
    }

//    @Data
//    public static class ProductOrder {
//        private String orderNo;
//        private String tradeNo;
//    }
//    // 使用示例
//    public static void main(String[] args) {
//        // 模拟生成并设置订单号和交易单号
//        ProductOrder productOrder = new ProductOrder();
//        // 设置订单号
//        productOrder.setOrderNo(generateOrderNo());
//        // 设置交易单号
//        productOrder.setTradeNo(generateTradeNo());
//
//        // 打印结果示例
//        System.out.println("订单号：" + productOrder.getOrderNo());
//        System.out.println("交易单号：" + productOrder.getTradeNo());
//    }
}