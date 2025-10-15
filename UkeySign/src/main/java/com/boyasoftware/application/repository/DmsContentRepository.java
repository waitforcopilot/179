package com.boyasoftware.application.repository;

import com.boyasoftware.application.model.DmsContent;
import com.mongodb.BasicDBObject;
import com.mongodb.client.FindIterable;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;

public interface DmsContentRepository {

    void save(DmsContent dmsContent);

    DmsContent get(Query query);

    List<DmsContent> getList(Query query);

    List<DmsContent> findAll();

    UpdateResult update(Query query, Update update);

    UpdateResult updateMulti(Query query, Update update);

    void delete(Query query);

    FindIterable<Document> find(BasicDBObject basicDBObject);

    void insertOne(Document doc);
}
