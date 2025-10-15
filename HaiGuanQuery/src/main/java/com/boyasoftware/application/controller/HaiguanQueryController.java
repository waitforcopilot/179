package com.boyasoftware.application.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.boyasoftware.application.model.DmsContent;
import com.boyasoftware.application.repository.DmsContentRepository;
import com.mongodb.BasicDBObject;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.jms.core.JmsMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
public class HaiguanQueryController {
    private static final Logger logger = LoggerFactory.getLogger(HaiguanQueryController.class);

    @Autowired
    private DmsContentRepository dmsContentRepository;

    @Autowired
    private JmsMessagingTemplate jmsMessagingTemplate;

    @PostMapping("/haiguan/platDataOpen")
    public Map<String, Object> platDataOpen(@RequestParam(value = "openReq") String openReq) {
        logger.info("------>接受海关数据回执请求报文：" + openReq);

        try {
            /* 判断查询记录是否已经存在 */

            JSONObject object = JSONObject.parseObject(openReq);
            String sessionID = object.getString("sessionID");
            String orderNo = object.getString("orderNo");

            Query query = new Query(Criteria.where("data.orderNo.iv").is(orderNo));
            DmsContent dmsContent = dmsContentRepository.get(query);
            //更新
            if (dmsContent != null) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                JSONArray uploadStatusJsonArray = new JSONArray();
                JSONObject uploadStatus = new JSONObject();
                uploadStatus.put("value", "0");
                uploadStatus.put("label", "待上报");
                uploadStatusJsonArray.add(uploadStatus);
                Update update = new Update().set("data.uploadStatus.iv", uploadStatusJsonArray).set("data.addTime.iv", format.format(new Date())).set("data.retry.iv", 0);
                UpdateResult result = dmsContentRepository.update(query, update);
                /* 发送到消息队列，触发消费者加签上报 */
                // jmsMessagingTemplate.convertAndSend("payCheck.queue", openReq);

            } else {
                // 接收查询并增加记录
                Document instert = new Document();
                String id = UUID.randomUUID().toString();
                instert.put("id", id);
                instert.put("contentId", id);
                instert.remove("_id");
                instert.put("schemaId", "558408b0-027c-11ed-be0c-b1ab77b5dc2e");
                instert.put("schemaName", "payCheck");
                instert.put("status", "Draft");
                instert.put("version", 0);

                BasicDBObject payCheck = new BasicDBObject();
                payCheck.put("sessionID", new BasicDBObject("iv", sessionID));
                payCheck.put("orderNo", new BasicDBObject("iv", orderNo));
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                payCheck.put("addTime", new BasicDBObject("iv", simpleDateFormat.format(new Date())));

                JSONArray uploadStatusJsonArray = new JSONArray();
                JSONObject uploadStatus = new JSONObject();
                uploadStatus.put("value", "0");
                uploadStatus.put("label", "待上报");
                uploadStatusJsonArray.add(uploadStatus);
                payCheck.put("uploadStatus", new BasicDBObject("iv", uploadStatusJsonArray));
                payCheck.put("retry", new BasicDBObject("iv", 0));
                instert.put("data", payCheck);
                dmsContentRepository.insertOne(instert);
                /* 发送到消息队列，触发消费者加签上报 */
                jmsMessagingTemplate.convertAndSend("payCheck.queue", openReq);
            }
            /* 返回报文给海关 */
            Map<String, Object> result = new HashMap<>();
            result.put("code", "10000");
            result.put("message", "接收成功!");
            result.put("serviceTime", System.currentTimeMillis());
            return result;
        } catch (Exception ex) {
            logger.error("上报处理失败：" + ex);
            /* 返回报文给海关 */
            Map<String, Object> result = new HashMap<>();
            result.put("code", "20000");
            result.put("message", "失败");
            result.put("serviceTime", System.currentTimeMillis());
            return result;
        }
    }
}