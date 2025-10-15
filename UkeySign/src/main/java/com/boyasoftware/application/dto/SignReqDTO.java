package com.boyasoftware.application.dto;

/**
 * 加签dto
 * <p>
 *
 * @author: 张弓
 * @date: 2018/12/27
 * @version: 1.0.0
 */
public class SignReqDTO {

    /**
     * 处理的唯一标识可以用sessionId
     */
    private String key;

    private Message message;

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

}
