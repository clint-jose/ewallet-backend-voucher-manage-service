package com.zimblesystems.voucher.model.logs.voucher;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zimblesystems.voucher.model.entity.Voucher;
import com.zimblesystems.voucher.model.logs.LogMessage;
import io.quarkus.runtime.annotations.RegisterForReflection;

@JsonInclude(JsonInclude.Include.NON_NULL)
@RegisterForReflection
public class VoucherDeleteLog extends LogMessage {

    private Voucher voucher = new Voucher();

    public Voucher getVoucherDataRequest() {
        return voucher;
    }

    public void setVoucherDataRequest(Voucher voucher) {
        this.voucher = voucher;
    }
}
