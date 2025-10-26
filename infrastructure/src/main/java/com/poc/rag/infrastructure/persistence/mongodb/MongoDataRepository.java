
package com.poc.rag.infrastructure.persistence.mongodb;

import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoDatabase;

public class MongoDataRepository{

    private final MongoDatabase database;

    public MongoDataRepository(MongoDatabase database) {
        this.database = database;
    }

    public AggregateIterable<Document> aggregate(List<? extends Bson> pipeline) {
        return database.getCollection("tu_coleccion").aggregate(pipeline);
    }
    
}
