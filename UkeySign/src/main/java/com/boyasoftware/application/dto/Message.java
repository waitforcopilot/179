package com.boyasoftware.application.dto;

public class Message {

    /**
     * 指令名称
     */
    private String _method;

    private String _id;

    private Args args;

    public String get_method() {
        return _method;
    }

    public void set_method(String _method) {
        this._method = _method;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public Args getArgs() {
        return args;
    }

    public void setArgs(Args args) {
        this.args = args;
    }
}
