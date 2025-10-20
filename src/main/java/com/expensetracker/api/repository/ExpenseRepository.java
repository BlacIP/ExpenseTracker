package com.expensetracker.api.repository;

import com.expensetracker.api.model.CategorySummary;
import com.expensetracker.api.model.Expense;
import com.expensetracker.api.model.MonthlySummary;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class ExpenseRepository {

    private static final String COLLECTION_NAME = "expenses";

    private final MongoCollection<Document> collection;

    public ExpenseRepository(MongoDatabase database) {
        this.collection = database.getCollection(COLLECTION_NAME);
        ensureIndexes();
    }

    public Expense insert(Expense expense) {
        Document document = toDocument(expense);
        document.remove("_id");
        collection.insertOne(document);
        ObjectId id = document.getObjectId("_id");
        expense.setId(id.toHexString());
        return expense;
    }

    public Expense update(Expense expense) {
        if (expense.getId() == null) {
            throw new IllegalArgumentException("Expense id is required for update");
        }
        Document document = toDocument(expense);
        ObjectId id = new ObjectId(expense.getId());
        collection.replaceOne(Filters.and(
                        Filters.eq("_id", id),
                        Filters.eq("userId", new ObjectId(expense.getUserId()))
                ),
                document,
                new ReplaceOptions().upsert(false));
        return expense;
    }

    public Optional<Expense> findByIdForUser(String expenseId, String userId) {
        ObjectId id = new ObjectId(expenseId);
        Document doc = collection.find(Filters.and(
                Filters.eq("_id", id),
                Filters.eq("userId", new ObjectId(userId))
        )).first();
        if (doc == null) {
            return Optional.empty();
        }
        return Optional.of(toExpense(doc));
    }

    public List<Expense> findAllByUser(String userId) {
        List<Expense> expenses = new ArrayList<>();
        collection.find(Filters.eq("userId", new ObjectId(userId)))
                .forEach(doc -> expenses.add(toExpense(doc)));
        return expenses;
    }

    public boolean deleteById(String expenseId, String userId) {
        ObjectId id = new ObjectId(expenseId);
        return collection.deleteOne(Filters.and(
                Filters.eq("_id", id),
                Filters.eq("userId", new ObjectId(userId))
        )).getDeletedCount() > 0;
    }

    public List<CategorySummary> totalsByCategory(String userId) {
        List<CategorySummary> summaries = new ArrayList<>();
        collection.aggregate(List.of(
                Aggregates.match(Filters.eq("userId", new ObjectId(userId))),
                Aggregates.group("$category", Accumulators.sum("total", "$amount")),
                Aggregates.sort(Sorts.ascending("_id"))
        )).forEach(doc -> {
            String category = doc.getString("_id");
            if (category == null || category.isBlank()) {
                category = "Uncategorized";
            }
            Decimal128 totalValue = doc.get("total", Decimal128.class);
            BigDecimal total = totalValue == null ? BigDecimal.ZERO : totalValue.bigDecimalValue();
            summaries.add(new CategorySummary(category, total));
        });
        return summaries;
    }

    public List<MonthlySummary> totalsByMonth(String userId) {
        List<MonthlySummary> summaries = new ArrayList<>();
        collection.aggregate(List.of(
                Aggregates.match(Filters.eq("userId", new ObjectId(userId))),
                Aggregates.group("$yearMonth", Accumulators.sum("total", "$amount")),
                Aggregates.sort(Sorts.ascending("_id"))
        )).forEach(doc -> {
            String yearMonth = doc.getString("_id");
            if (yearMonth == null) {
                yearMonth = "";
            }
            Decimal128 totalValue = doc.get("total", Decimal128.class);
            BigDecimal total = totalValue == null ? BigDecimal.ZERO : totalValue.bigDecimalValue();
            summaries.add(new MonthlySummary(yearMonth, total));
        });
        return summaries;
    }

    private void ensureIndexes() {
        collection.createIndex(Indexes.compoundIndex(
                Indexes.ascending("userId"),
                Indexes.descending("date")
        ));
        collection.createIndex(Indexes.ascending("userId", "category"));
        collection.createIndex(Indexes.ascending("userId", "yearMonth"));
    }

    private Document toDocument(Expense expense) {
        Document doc = new Document();
        if (expense.getId() != null) {
            doc.put("_id", new ObjectId(expense.getId()));
        }
        doc.put("userId", new ObjectId(expense.getUserId()));
        doc.put("amount", new Decimal128(expense.getAmount()));
        doc.put("category", expense.getCategory());
        doc.put("note", expense.getNote());
        doc.put("date", expense.getDate().toString());
        doc.put("yearMonth", expense.getYearMonth());
        doc.put("createdAt", Date.from(expense.getCreatedAt()));
        doc.put("updatedAt", Date.from(expense.getUpdatedAt()));
        return doc;
    }

    private Expense toExpense(Document doc) {
        ObjectId id = doc.getObjectId("_id");
        ObjectId userId = doc.getObjectId("userId");
        Decimal128 amountValue = doc.get("amount", Decimal128.class);
        Date createdAt = doc.getDate("createdAt");
        Date updatedAt = doc.getDate("updatedAt");

        Expense expense = new Expense();
        expense.setId(id != null ? id.toHexString() : null);
        expense.setUserId(userId != null ? userId.toHexString() : null);
        expense.setAmount(amountValue != null ? amountValue.bigDecimalValue() : BigDecimal.ZERO);
        expense.setCategory(doc.getString("category"));
        expense.setNote(doc.getString("note"));
        expense.setDate(LocalDate.parse(doc.getString("date")));
        expense.setYearMonth(doc.getString("yearMonth"));
        expense.setCreatedAt(createdAt != null ? createdAt.toInstant() : Instant.now());
        expense.setUpdatedAt(updatedAt != null ? updatedAt.toInstant() : Instant.now());
        return expense;
    }
}
