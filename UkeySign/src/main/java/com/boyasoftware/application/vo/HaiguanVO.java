package com.boyasoftware.application.vo;

import com.alibaba.fastjson2.annotation.JSONType;
import lombok.Data;

import java.util.List;

@Data
@JSONType(orders = {"sessionID", "payExchangeInfoHead", "payExchangeInfoLists", "serviceTime", "certNo", "signValue"})
public class HaiguanVO {
    //@JSONType很重要作用就是JSON化的时候数据的排序
    //@JSONType(orders={"sessionID","payExchangeInfoHead","payExchangeInfoLists","serviceTime","certNo","signValue"})

    /**
     * 海关发起请求时，平台接收的会话ID
     */
    public String sessionID;

    public PayExchangeInfoHead payExchangeInfoHead;

    public List<PayExchangeInfoLists> payExchangeInfoLists;
    /**
     * 返回时的系统时间 时间戳的字符串
     */
    public String serviceTime;
    /**
     * 证书编号
     */
    public String certNo;
    /**
     * 签名结果值
     */
    public String signValue;

}