package com.boyasoftware.application.socket;

/**
 * 处理回调
 */
public interface WebCallback {

    /**
     * 处理返回信息
     */
    void message(String key, Object param);

    /**
     * 处理错误信息
     */
    void error(Object param);
}
