package com.expensetracker.api.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoConfig {

    @Value("${app.mongo.uri}")
    private String mongoUri;

    @Value("${app.mongo.database}")
    private String databaseName;

    @Bean
    public MongoClient mongoClient() {
        if (mongoUri == null || mongoUri.isBlank()) {
            throw new IllegalStateException("Missing MongoDB connection string. Set app.mongo.uri.");
        }
        ConnectionString connectionString = new ConnectionString(mongoUri);
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();
        return MongoClients.create(settings);
    }

    @Bean
    public MongoDatabase mongoDatabase(MongoClient mongoClient) {
        if (databaseName == null || databaseName.isBlank()) {
            throw new IllegalStateException("Missing MongoDB database name. Set app.mongo.database.");
        }
        return mongoClient.getDatabase(databaseName);
    }
}

