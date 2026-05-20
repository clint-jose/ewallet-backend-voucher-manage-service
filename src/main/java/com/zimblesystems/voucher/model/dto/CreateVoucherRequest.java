package com.zimblesystems.voucher.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateVoucherRequest {

    /** Optional — auto-generated UUID if omitted. */
    public String voucherId;

    @NotBlank(message = "customerNumber is mandatory")
    public String customerNumber;

    public String instrumentNumber;

    public String transactionId;

    @NotNull(message = "amount is mandatory")
    public BigDecimal amount;

    @NotNull(message = "expiry is mandatory")
    public LocalDate expiry;
}
