package com.zimblesystems.voucher.model.logs.voucher;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zimblesystems.voucher.model.entity.Voucher;
import com.zimblesystems.voucher.model.logs.LogMessage;
import io.quarkus.runtime.annotations.RegisterForReflection;

@JsonInclude(JsonInclude.Include.NON_NULL)
@RegisterForReflection
public class VoucherModifyLog extends LogMessage {

    private Voucher voucher = new Voucher();
    private VoucherRptLog voucherRptLog = new VoucherRptLog();

    public Voucher getVoucherDataRequest() {
        return voucher;
    }

    public void setVoucherDataRequest(Voucher voucher) {
        this.voucher = voucher;
    }

    public VoucherRptLog getVoucherDataRptLog() {
        return voucherRptLog;
    }

    public void setVoucherDataRptLog(VoucherRptLog voucherRptLog) {
        this.voucherRptLog = voucherRptLog;
    }
}
