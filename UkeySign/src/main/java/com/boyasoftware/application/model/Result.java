package com.boyasoftware.application.model;

import lombok.Data;

@Data
public class Result {

    private String code;
    private String message;
    private int total;
    private long serviceTime;

}
