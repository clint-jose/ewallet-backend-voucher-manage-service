package com.zimblesystems.voucher.model.entity;

import com.zimblesystems.voucher.model.enums.VoucherStatus;
import io.quarkus.mongodb.panache.common.MongoEntity;
import io.quarkus.mongodb.panache.reactive.ReactivePanacheMongoEntity;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@MongoEntity(collection = "voucher", database = "auth")
public class Voucher extends ReactivePanacheMongoEntity {

    @BsonProperty("voucher_id")
    public String voucherId;

    @BsonProperty("customer_number")
    public String customerNumber;

    @BsonProperty("instrument_number")
    public String instrumentNumber;

    @BsonProperty("transaction_id")
    public String transactionId;

    @BsonProperty("amount")
    public BigDecimal amount;

    @BsonProperty("expiry")
    public LocalDate expiry;

    @BsonProperty("status")
    public VoucherStatus status;

    @BsonProperty("created_at")
    public Instant createdAt;

    @BsonProperty("updated_at")
    public Instant updatedAt;
}
