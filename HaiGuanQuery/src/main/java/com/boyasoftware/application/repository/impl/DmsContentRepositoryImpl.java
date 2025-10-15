package com.boyasoftware.application.repository.impl;

import com.boyasoftware.application.model.DmsContent;
import com.boyasoftware.application.repository.DmsContentRepository;
import com.mongodb.BasicDBObject;
import com.mongodb.client.FindIterable;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;

@Component
public class DmsContentRepositoryImpl implements DmsContentRepository {

    @Autowired
    private MongoTemplate mongoTemplate;


    @Override
    public void save(DmsContent dmsContent) {
        mongoTemplate.save(dmsContent);
    }

    @Override
    public DmsContent get(Query query) {
        return mongoTemplate.findOne(query, DmsContent.class);
    }

    @Override
    public List<DmsContent> getList(Query query) {
        return mongoTemplate.find(query, DmsContent.class);
    }

    @Override
    public List<DmsContent> findAll() {
        return mongoTemplate.findAll(DmsContent.class);
    }

    @Override
    public UpdateResult update(Query query, Update update) {
        return mongoTemplate.updateFirst(query, update, DmsContent.class);
    }

    public UpdateResult updateMulti(Query query, Update update) {
        return mongoTemplate.updateMulti(query, update, DmsContent.class);
    }

    @Override
    public void delete(Query query) {
        mongoTemplate.remove(query, DmsContent.class);
    }

    @Override
    public FindIterable<Document> find(BasicDBObject basicDBObject) {
        return mongoTemplate.getCollection("dms-content").find(basicDBObject);
    }

    @Override
    public void insertOne(Document doc) {
        mongoTemplate.getCollection("dms-content").insertOne(doc);
    }
}
