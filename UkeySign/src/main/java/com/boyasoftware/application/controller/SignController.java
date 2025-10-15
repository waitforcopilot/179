package com.boyasoftware.application.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.boyasoftware.application.dto.Args;
import com.boyasoftware.application.dto.Message;
import com.boyasoftware.application.dto.SignReqDTO;
import com.boyasoftware.application.model.ResponseBean;
import com.boyasoftware.application.repository.DmsContentRepository;
import com.boyasoftware.application.service.OrderService;
import com.boyasoftware.application.socket.WebCallback;
import com.boyasoftware.application.socket.WebSocketClientHandle;
import com.boyasoftware.application.vo.HaiguanVO;
import com.mongodb.client.result.UpdateResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.CompletableFuture;

/**
 * 加签入口
 */
@RestController
public class SignController {

    @Autowired
    private WebSocketClientHandle webSocketClientHandle;

    @Autowired
    private DmsContentRepository dmsContentRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private OrderService orderService;

    private static final Logger LOGGER = LoggerFactory.getLogger(SignController.class);

    private HaiguanVO haiguanVO;

    /**
     * 加签调用方法
     */
    @PostMapping("/haiguan/cusSpcSignPemDataAsPEM")
    @ResponseBody
    public void cusSpcSignPemDataAsPEM(@RequestBody String orderNo, String sessionID) {
        try {
            //查询订单信息
            haiguanVO = orderService.putPostMsg(orderNo, sessionID);

            Message message = new Message();
            message.set_id("1");
            message.set_method("cus-sec_SpcSignDataAsPEM");
            Args args = new Args();
            //待加签的数据
            String signData = orderService.apptenBufferUtils(JSONObject.parseObject(JSONObject.toJSONString(haiguanVO)));
            args.setInData(signData);
            args.setPasswd("88888888");
            message.setArgs(args);

            if (haiguanVO != null) {
                CompletableFuture.supplyAsync(() -> {
                    webSocketClientHandle.send(haiguanVO.getSessionID(), JSONObject.toJSONString(message), new WebCallback() {
                        @Override
                        public void message(String key, Object param) {
                            LOGGER.info("key-{}, message-{}", key, param);
                            if (!StringUtils.isEmpty(param)) {
                                JSONObject jsonObject = JSONObject.parseObject(String.valueOf(param));
                                Integer id = jsonObject.getInteger("_id");
                                if (id != null && id == 1) {
                                    //返回签名数据
                                    JSONObject args = jsonObject.getJSONObject("_args");
                                    JSONArray data = args.getJSONArray("Data");
                                    String signValue = data.getString(0);
                                    LOGGER.info("key-{}, signValue-{}", key, signValue);
                                    haiguanVO.setSignValue(signValue);
                                }
                            }
                        }

                        @Override
                        public void error(Object param) {
                            haiguanVO.setSignValue(null);
                            LOGGER.error("error-{}", param);
                        }
                    });
                    try {
                        Thread.sleep(4000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    return haiguanVO;
                }).thenAccept(sendData -> {
                    try {
                        if (haiguanVO.getSignValue() != null) {
                            String payExInfoStr = JSON.toJSONString(haiguanVO);
                            //请求地址
                            String url = "https://swapptest.singlewindow.cn/ceb2grab/grab/realTimeDataUpload";

                            // 请求头设置,x-www-form-urlencoded格式的数据
                            HttpHeaders headers = new HttpHeaders();
                            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                            //提交参数设置
                            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
                            map.add("payExInfoStr", payExInfoStr);
                            // 组装请求体
                            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
                            //发起请求
                            String response = restTemplate.postForObject(url, request, String.class);
                            LOGGER.info("response-{}", response);

                            ResponseBean responseBean = JSON.parseObject(response, ResponseBean.class);

                            /**更新查询记录状态**/
                            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            JSONArray uploadStatusJsonArray = new JSONArray();
                            JSONObject uploadStatus = new JSONObject();
                            if (responseBean.getCode().equals("10000")) {
                                uploadStatus.put("value", "1");
                                uploadStatus.put("label", "上报成功");
                            } else {
                                uploadStatus.put("value", "2");
                                uploadStatus.put("label", "上报失败");
                            }
                            uploadStatusJsonArray.add(uploadStatus);
                            Query query = new Query(Criteria.where("data.orderNo.iv").is(orderNo));
                            Update update = new Update().set("data.uploadStatus.iv", uploadStatusJsonArray).set("data.backTime.iv", format.format(new Date()));
                            UpdateResult result = dmsContentRepository.update(query, update);
                            System.out.println(format.format(new Date()) + "  更新[" + orderNo + "]：" + result);
                        }
                    } catch (Exception ex) {
                        LOGGER.error("error-{}", ex.getMessage());
                    }
                });
            }
        } catch (Exception ex) {
            LOGGER.error("error-{}", ex.getMessage());
        }
    }
}
