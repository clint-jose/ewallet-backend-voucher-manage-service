package com.zimblesystems.voucher.model.logs.voucher;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zimblesystems.voucher.model.logs.logDefinitions.BeforeAfterLogFields;
import io.quarkus.runtime.annotations.RegisterForReflection;

@JsonInclude(JsonInclude.Include.NON_NULL)
@RegisterForReflection
public class VoucherRptLog {

    @JsonProperty("status")
    public BeforeAfterLogFields status;

    @JsonProperty("amount")
    public BeforeAfterLogFields amount;

    @JsonProperty("expiry")
    public BeforeAfterLogFields expiry;
}
