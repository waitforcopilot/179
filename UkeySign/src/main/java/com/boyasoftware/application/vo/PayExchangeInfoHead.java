package com.boyasoftware.application.vo;

import com.alibaba.fastjson2.annotation.JSONType;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JSONType(orders = {"guid", "initalRequest", "initalResponse", "ebpCode", "payCode", "payTransactionId", "totalAmount", "currency", "verDept", "tradingTime"})
public class PayExchangeInfoHead {

    /**
     * 系统唯一序号
     */
    public String guid;
    /**
     * 支付原始请求
     */
    public String initalRequest;
    /**
     * 支付原始响应
     */
    public String initalResponse;
    /**
     * 电商平台代码
     */
    public String ebpCode;
    /**
     * 支付企业代码
     */
    public String payCode;
    /**
     * 交易流水号
     */
    public String payTransactionId;
    /**
     * 交易金额 单位：元
     */
    public BigDecimal totalAmount;
    /**
     * 币制  人民币：142
     */
    public String currency;
    /**
     * 验核机构
     */
    public String verDept;
    /** 支付类型（非必填所以不填）  */
    //public String payType;
    /**
     * 交易成功时间
     */
    public String tradingTime;
    /** 备注 （非必填所以不填） */
    //public String note;
}
