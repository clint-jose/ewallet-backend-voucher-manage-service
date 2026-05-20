package com.zimblesystems.voucher.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class VoucherResponse {

    public String voucherId;
    public String customerNumber;
    public String instrumentNumber;
    public String transactionId;
    public BigDecimal amount;
    public LocalDate expiry;
    public String status;
    public String createdAt;
    public String updatedAt;
}
