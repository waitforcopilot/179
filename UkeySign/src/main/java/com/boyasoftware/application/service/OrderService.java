package com.boyasoftware.application.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.boyasoftware.application.model.DmsContent;
import com.boyasoftware.application.repository.DmsContentRepository;
import com.boyasoftware.application.vo.GoodsInfo;
import com.boyasoftware.application.vo.HaiguanVO;
import com.boyasoftware.application.vo.PayExchangeInfoHead;
import com.boyasoftware.application.vo.PayExchangeInfoLists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private DmsContentRepository dmsContentRepository;

    public HaiguanVO putPostMsg(String orderNo, String sessionID) {
        try {

            Query query = new Query(Criteria.where("schemaName").is("orderinfor").andOperator(Criteria.where("data.orderno.iv").is(orderNo)));
            DmsContent dmsContent = dmsContentRepository.get(query);

            JSONObject data = JSONObject.parseObject(dmsContent.getData());

            String id = dmsContent.getContentId();

            JSONObject initalRequestStr = data.getJSONObject("initalRequest").getJSONObject("iv");

            String appid = initalRequestStr.getString("appid");
            String attach = initalRequestStr.getString("attach");
            String total_fee = initalRequestStr.getString("total_fee");
            String out_trade_no = initalRequestStr.getString("out_trade_no");
            String nonce_str = initalRequestStr.getString("nonce_str");
            String sign = initalRequestStr.getString("sign");
            String openid = initalRequestStr.getString("openid");
            String body = initalRequestStr.getString("body");


            JSONObject initalResponseStr = data.getJSONObject("initalResponse").getJSONObject("iv");

            String mch_id = initalResponseStr.getString("mchid");
            String bank_type = initalResponseStr.getString("bank_type");
            String success_time = initalResponseStr.getString("success_time");
            String transaction_id = initalResponseStr.getString("transaction_id");


            PayExchangeInfoHead payhead = new PayExchangeInfoHead();
            payhead.setGuid(id);
            //电商平台代码
            payhead.setEbpCode("111496A0YB");
            payhead.setPayCode("4403160BUF");
            payhead.setInitalRequest("<xml><appid>" + appid + "</appid>" +
                    "<mch_id>" + mch_id + "</mch_id><device_info>WEB</device_info>" +
                    "<nonce_str>" + nonce_str + "</nonce_str>" +
                    "<sign>" + sign + "</sign>" +
                    "<body>" + body + "</body>" +
                    "<attach>" + attach + "</attach>" +
                    "<out_trade_no>" + out_trade_no + "</out_trade_no>" +
                    "<total_fee>" + total_fee + "</total_fee>" +
                    "<spbill_create_ip>" + initalRequestStr.getString("spbill_create_ip") + "</spbill_create_ip>" +
                    "<time_start></time_start><time_expire></time_expire><goods_tag></goods_tag>" +
                    "<notify_url>" + initalRequestStr.getString("notify_url") + "</notify_url><trade_type>JSAPI</trade_type>" +
                    "<product_id>" + id + "</product_id>" +
                    "<openid>" + openid + "</openid></xml>");
            payhead.setInitalResponse("<xml><appid><![CDATA[" + appid + "]]></appid>" +
                    "<attach><![CDATA[" + attach + "]]></attach><bank_type><![CDATA[" + bank_type + "]]></bank_type><cash_fee><![CDATA[" + total_fee + "]]></cash_fee><device_info><![CDATA[WEB]]></device_info><fee_type><![CDATA[CNY]]></fee_type><is_subscribe><![CDATA[N]]></is_subscribe>" +
                    "<mch_id><![CDATA[" + mch_id + "]]></mch_id>" +
                    "<nonce_str><![CDATA[" + nonce_str + "]]></nonce_str>" +
                    "<openid><![CDATA[" + openid + "]]></openid>" +
                    "<out_trade_no><![CDATA[" + out_trade_no + "]]></out_trade_no><result_code><![CDATA[SUCCESS]]></result_code><return_code><![CDATA[SUCCESS]]></return_code>" +
                    "<sign><![CDATA[" + sign + "]]></sign>" +
                    "<time_end><![CDATA[" + success_time + "]]></time_end>" +
                    "<total_fee>" + total_fee + "</total_fee><trade_type><![CDATA[JSAPI]]></trade_type>" +
                    "<transaction_id><![CDATA[=" + transaction_id + "]]></transaction_id></xml>");

            payhead.setPayTransactionId(transaction_id);

            BigDecimal totalMoney = data.getJSONObject("payAmount").getBigDecimal("iv").setScale(2, BigDecimal.ROUND_HALF_UP);
            payhead.setTotalAmount(totalMoney);

            payhead.setCurrency("142");
            payhead.setVerDept("2");
            //payhead.setPayType("1");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String formatdate = sdf.format(new Date());
            payhead.setTradingTime(formatdate);
            //payhead.setNote("");

            List<GoodsInfo> goodsInfoList = new ArrayList<>();
            GoodsInfo goodsInfo = new GoodsInfo();
            goodsInfo.setGname(body);
            goodsInfo.setItemLink("");
            goodsInfoList.add(goodsInfo);

            List<PayExchangeInfoLists> payLists = new ArrayList<>();
            PayExchangeInfoLists payInfo = new PayExchangeInfoLists();
            payInfo.setOrderNo(orderNo);
            payInfo.setGoodsInfo(goodsInfoList);
            payInfo.setRecpAccount("0200059009200375002");
            //企业代码
            payInfo.setRecpCode("91110112MA00440L1N");
            payInfo.setRecpName("北京名扬中星科技有限公司");
            payLists.add(payInfo);

            HaiguanVO haiguanVO = new HaiguanVO();
            haiguanVO.setSessionID(sessionID);
            haiguanVO.setPayExchangeInfoHead(payhead);
            haiguanVO.setPayExchangeInfoLists(payLists);
            String st = String.valueOf(System.currentTimeMillis());
            haiguanVO.setServiceTime(st);
            haiguanVO.setCertNo("0179b32f");
            return haiguanVO;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String apptenBufferUtils(JSONObject parmar) {

        StringBuffer buffer = new StringBuffer();
        buffer.append("\"sessionID\":\"" + parmar.get("sessionID") + "\"");
        buffer.append("||");
        buffer.append("\"payExchangeInfoHead\":\"" + parmar.get("payExchangeInfoHead") + "\"");
        buffer.append("||");
        buffer.append("\"payExchangeInfoLists\":\"" + parmar.get("payExchangeInfoLists") + "\"");
        buffer.append("||");
        buffer.append("\"serviceTime\":\"" + parmar.get("serviceTime") + "\"");

        return buffer.toString();
    }
}
