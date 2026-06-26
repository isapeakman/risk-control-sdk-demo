package com.bank.risk.as400;

import lombok.Data;

/**
 * AS400风控响应
 * <p>
 * AS400接口的定长报文格式:
 * <pre>
 * |位置|字段|长度|说明|
 * |1-3|返回码|3|000=通过 001=拒绝 002=审核|
 * |4-8|风控评分|5|00000-99999|
 * |9-58|命中规则|50|命中的规则编号,逗号分隔|
 * |59-68|建议|10|PASS/REJECT/REVIEW|
 * |69-100|保留|32|
 * </pre>
 * 总长度: 100字节
 * </p>
 */
@Data
public class As400RiskResponse {

    public static final int LENGTH_RETURN_CODE = 3;
    public static final int LENGTH_RISK_SCORE = 5;
    public static final int LENGTH_HIT_RULES = 50;
    public static final int LENGTH_SUGGESTION = 10;
    public static final int LENGTH_RESERVED = 32;

    public static final int TOTAL_LENGTH =
            LENGTH_RETURN_CODE +
            LENGTH_RISK_SCORE +
            LENGTH_HIT_RULES +
            LENGTH_SUGGESTION +
            LENGTH_RESERVED; // 100

    /**
     * 返回码 (3位)
     * 000 = 通过
     * 001 = 拒绝
     * 002 = 人工审核
     */
    private String returnCode;

    /**
     * 风控评分 (5位)
     * 00000 - 99999
     */
    private String riskScore;

    /**
     * 命中的规则 (50位)
     * 规则编号用逗号分隔
     */
    private String hitRules;

    /**
     * 建议 (10位)
     * PASS / REJECT / REVIEW
     */
    private String suggestion;

    /**
     * 保留字段 (32位)
     */
    private String reserved;

    /**
     * 解析定长响应报文
     *
     * @param fixedLengthResponse 定长报文字符串(100字节)
     * @return As400RiskResponse对象
     */
    public static As400RiskResponse parse(String fixedLengthResponse) {
        if (fixedLengthResponse == null || fixedLengthResponse.length() != TOTAL_LENGTH) {
            throw new IllegalArgumentException(
                    "AS400响应报文长度不正确: 期望" + TOTAL_LENGTH + ", 实际" +
                    (fixedLengthResponse == null ? "null" : fixedLengthResponse.length()));
        }

        As400RiskResponse response = new As400RiskResponse();

        int position = 0;

        // 1-3: 返回码
        response.returnCode = fixedLengthResponse.substring(position, position + LENGTH_RETURN_CODE).trim();
        position += LENGTH_RETURN_CODE;

        // 4-8: 风控评分
        response.riskScore = fixedLengthResponse.substring(position, position + LENGTH_RISK_SCORE).trim();
        position += LENGTH_RISK_SCORE;

        // 9-58: 命中规则
        response.hitRules = fixedLengthResponse.substring(position, position + LENGTH_HIT_RULES).trim();
        position += LENGTH_HIT_RULES;

        // 59-68: 建议
        response.suggestion = fixedLengthResponse.substring(position, position + LENGTH_SUGGESTION).trim();
        position += LENGTH_SUGGESTION;

        // 69-100: 保留
        response.reserved = fixedLengthResponse.substring(position, position + LENGTH_RESERVED).trim();

        return response;
    }

    /**
     * 获取返回码枚举
     */
    public ReturnCode getReturnCodeEnum() {
        return ReturnCode.fromCode(this.returnCode);
    }

    /**
     * 获取风控评分数值
     */
    public int getRiskScoreValue() {
        try {
            return Integer.parseInt(this.riskScore);
        } catch (NumberFormatException e) {
            return 99999;
        }
    }

    /**
     * 返回码枚举
     */
    public enum ReturnCode {
        PASS("000"),
        REJECT("001"),
        REVIEW("002");

        private final String code;

        ReturnCode(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }

        public static ReturnCode fromCode(String code) {
            for (ReturnCode rc : values()) {
                if (rc.code.equals(code.trim())) {
                    return rc;
                }
            }
            throw new IllegalArgumentException("未知的AS400返回码: " + code);
        }
    }
}
