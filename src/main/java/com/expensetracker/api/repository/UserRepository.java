package com.expensetracker.api.repository;

import com.expensetracker.api.model.UserAccount;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Repository
public class UserRepository {

    private static final String COLLECTION_NAME = "users";

    private final MongoCollection<Document> collection;

    public UserRepository(MongoDatabase database) {
        this.collection = database.getCollection(COLLECTION_NAME);
        ensureIndexes();
    }

    public UserAccount insert(UserAccount user) {
        Document document = toDocument(user);
        document.remove("_id");
        collection.insertOne(document);
        user.setId(document.getObjectId("_id").toHexString());
        return user;
    }

    public Optional<UserAccount> findByEmail(String email) {
        Document document = collection.find(Filters.eq("email", email.toLowerCase())).first();
        return Optional.ofNullable(document).map(this::toUserAccount);
    }

    public Optional<UserAccount> findById(String id) {
        Document document = collection.find(Filters.eq("_id", new ObjectId(id))).first();
        return Optional.ofNullable(document).map(this::toUserAccount);
    }

    public void update(UserAccount user) {
        if (user.getId() == null) {
            throw new IllegalArgumentException("User id is required for update");
        }
        Document document = toDocument(user);
        collection.replaceOne(Filters.eq("_id", new ObjectId(user.getId())), document);
    }

    private void ensureIndexes() {
        collection.createIndex(Indexes.ascending("email"), new IndexOptions().unique(true));
    }

    private Document toDocument(UserAccount user) {
        Document doc = new Document();
        if (user.getId() != null) {
            doc.put("_id", new ObjectId(user.getId()));
        }
        doc.put("email", user.getEmail().toLowerCase());
        doc.put("name", user.getName());
        doc.put("passwordHash", user.getPasswordHash());
        doc.put("createdAt", Date.from(user.getCreatedAt()));
        doc.put("updatedAt", Date.from(user.getUpdatedAt()));
        return doc;
    }

    private UserAccount toUserAccount(Document doc) {
        ObjectId id = doc.getObjectId("_id");
        Date createdAt = doc.getDate("createdAt");
        Date updatedAt = doc.getDate("updatedAt");

        UserAccount user = new UserAccount();
        user.setId(id != null ? id.toHexString() : null);
        user.setEmail(doc.getString("email"));
        user.setName(doc.getString("name"));
        user.setPasswordHash(doc.getString("passwordHash"));
        user.setCreatedAt(createdAt != null ? createdAt.toInstant() : Instant.now());
        user.setUpdatedAt(updatedAt != null ? updatedAt.toInstant() : Instant.now());
        return user;
    }
}

