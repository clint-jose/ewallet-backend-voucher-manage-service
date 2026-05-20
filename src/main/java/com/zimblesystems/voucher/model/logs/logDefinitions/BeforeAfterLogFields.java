package com.zimblesystems.voucher.model.logs.logDefinitions;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class BeforeAfterLogFields {

    private Object beforeValue;
    private Object afterValue;

    public Object getBeforeValue() {
        return beforeValue;
    }

    public void setBeforeValue(Object beforeValue) {
        this.beforeValue = beforeValue;
    }

    public Object getAfterValue() {
        return afterValue;
    }

    public void setAfterValue(Object afterValue) {
        this.afterValue = afterValue;
    }
}
