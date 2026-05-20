package com.zimblesystems.voucher.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum VoucherStatus {

    ACTIVE,
    REDEEMED,
    EXPIRED,
    CANCELLED;

    @JsonCreator
    public static VoucherStatus fromString(String value) {
        if (value == null) return null;
        try {
            return VoucherStatus.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid VoucherStatus: " + value);
        }
    }
}
