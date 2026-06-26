package com.bank.risk.as400;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * AS400工具类
 * 
 * 提供AS400接口相关的通用工具方法，包括：
 * - 交易时间格式化
 * - 字符串填充（左填充、右填充）
 * 
 * 该类为纯静态工具类，不可实例化。
 */
public final class As400Utils {

    /**
     * AS400交易时间格式器
     * 
     * 格式：HHmmssdd
     * - HH: 小时（24小时制，2位）
     * - mm: 分钟（2位）
     * - ss: 秒（2位）
     * - dd: 日期（2位）
     */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmmssdd");

    /**
     * 私有构造函数，防止实例化
     */
    private As400Utils() {
    }

    /**
     * 获取当前交易时间（AS400格式）
     * 
     * 返回格式：HHmmssdd（8位字符串）
     *
     * @return 当前交易时间字符串
     */
    public static String getCurrentTransTime() {
        return LocalDateTime.now().format(TIME_FORMATTER);
    }

    /**
     * 右填充字符串
     * 
     * 将字符串填充到指定长度，不足部分使用空格填充。
     * 如果字符串长度超过指定长度，截取前length个字符。
     *
     * @param str    原始字符串
     * @param length 目标长度
     * @return 填充后的字符串
     */
    public static String padRight(String str, int length) {
        if (str == null) str = "";
        if (str.length() >= length) {
            return str.substring(0, length);
        }
        StringBuilder sb = new StringBuilder(str);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /**
     * 左填充字符串
     * 
     * 将字符串填充到指定长度，不足部分使用指定字符填充。
     * 如果字符串长度超过指定长度，截取前length个字符。
     *
     * @param str     原始字符串
     * @param length  目标长度
     * @param padChar 填充字符
     * @return 填充后的字符串
     */
    public static String padLeft(String str, int length, char padChar) {
        if (str == null) str = "";
        if (str.length() >= length) {
            return str.substring(0, length);
        }
        StringBuilder sb = new StringBuilder();
        while (sb.length() < length - str.length()) {
            sb.append(padChar);
        }
        sb.append(str);
        return sb.toString();
    }
}
