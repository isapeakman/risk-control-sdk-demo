package com.bank.risk.as400;

import lombok.Data;

/**
 * AS400风控请求
 * <p>
 * AS400接口的定长报文格式:
 * <pre>
 * |位置|字段|长度|说明|
 * |1-10|交易流水号|10|
 * |11-20|账号|10|
 * |21-31|交易金额|11|右补0，分单位|
 * |32-39|交易时间|8|HHmmssdd|
 * |40-42|交易类型|3|001=存款 002=取款 003=转账|
 * |43-52|对方账号|10|转账时填写|
 * |53-72|客户姓名|20|右补空格|
 * |73-74|交易渠道|2|01=柜台 02=网银 03=手机|
 * |75-100|保留|26|
 * </pre>
 * 总长度: 100字节
 * </p>
 */
@Data
public class As400RiskRequest {

    private static final int LENGTH_TRANS_NO = 10;
    private static final int LENGTH_ACCOUNT_NO = 10;
    private static final int LENGTH_AMOUNT = 11;
    private static final int LENGTH_TRANS_TIME = 8;
    private static final int LENGTH_TRANS_TYPE = 3;
    private static final int LENGTH_COUNTER_PARTY = 10;
    private static final int LENGTH_CUSTOMER_NAME = 20;
    private static final int LENGTH_CHANNEL = 2;
    private static final int LENGTH_RESERVED = 26;

    public static final int TOTAL_LENGTH =
            LENGTH_TRANS_NO +
            LENGTH_ACCOUNT_NO +
            LENGTH_AMOUNT +
            LENGTH_TRANS_TIME +
            LENGTH_TRANS_TYPE +
            LENGTH_COUNTER_PARTY +
            LENGTH_CUSTOMER_NAME +
            LENGTH_CHANNEL +
            LENGTH_RESERVED;

    private String transNo;
    private String accountNo;
    private Long amountInCents;
    private String transTime;
    private String transType;
    private String counterPartyAccountNo;
    private String customerName;
    private String channel;
    private String reserved;

    /**
     * 转换为定长报文字符串
     */
    public String toFixedLengthString() {
        StringBuilder sb = new StringBuilder(TOTAL_LENGTH);

        sb.append(As400Utils.padRight(transNo, LENGTH_TRANS_NO));
        sb.append(As400Utils.padRight(accountNo, LENGTH_ACCOUNT_NO));
        sb.append(As400Utils.padLeft(String.valueOf(amountInCents), LENGTH_AMOUNT, '0'));
        sb.append(As400Utils.padRight(transTime, LENGTH_TRANS_TIME));
        sb.append(As400Utils.padRight(transType, LENGTH_TRANS_TYPE));
        sb.append(As400Utils.padRight(counterPartyAccountNo != null ? counterPartyAccountNo : "", LENGTH_COUNTER_PARTY));
        sb.append(As400Utils.padRight(customerName, LENGTH_CUSTOMER_NAME));
        sb.append(As400Utils.padRight(channel, LENGTH_CHANNEL));
        sb.append(As400Utils.padRight(reserved != null ? reserved : "", LENGTH_RESERVED));

        String result = sb.toString();
        if (result.length() != TOTAL_LENGTH) {
            throw new IllegalStateException("AS400请求报文长度不正确: 期望" + TOTAL_LENGTH + ", 实际" + result.length());
        }
        return result;
    }
}
