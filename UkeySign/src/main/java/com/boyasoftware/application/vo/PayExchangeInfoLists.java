package com.boyasoftware.application.vo;

import com.alibaba.fastjson2.annotation.JSONType;
import lombok.Data;

import java.util.List;

@Data
@JSONType(orders = {"orderNo", "goodsInfo", "recpAccount", "recpCode", "recpName"})
public class PayExchangeInfoLists {

    /**
     * 订单编号
     */
    public String orderNo;
    /**
     * 商品信息
     */
    public List<GoodsInfo> goodsInfo;
    /**
     * 收款账号
     */
    public String recpAccount;
    /**
     * 收款企业代码
     */
    public String recpCode;
    /**
     * 收款企业名称
     */
    public String recpName;

}
