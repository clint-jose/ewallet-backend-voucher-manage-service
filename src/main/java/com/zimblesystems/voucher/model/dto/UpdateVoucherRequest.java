package com.zimblesystems.voucher.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zimblesystems.voucher.model.enums.VoucherStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateVoucherRequest {

    /** Any combination of fields can be provided for a partial update. */
    public VoucherStatus status;

    public BigDecimal amount;

    public LocalDate expiry;
}
