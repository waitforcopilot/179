package com.boyasoftware.application.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@Document(collection = "dms-content")
public class DmsContent {

    @Id
    private String id;
    @Field
    private String contentId;
    @Field
    private String data;

}
