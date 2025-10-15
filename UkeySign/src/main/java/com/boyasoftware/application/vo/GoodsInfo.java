package com.boyasoftware.application.vo;

import com.alibaba.fastjson2.annotation.JSONType;
import lombok.Data;

@Data
@JSONType(orders = {"gname", "itemLink"})
public class GoodsInfo {

    /**
     * 商品名称
     */
    public String gname;
    /**
     * 商品展示链接地址
     */
    public String itemLink;

}
