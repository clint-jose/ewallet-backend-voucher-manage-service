package com.zimblesystems.voucher.model.logs;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.zimblesystems.voucher.model.logs.voucher.VoucherDeleteLog;
import com.zimblesystems.voucher.model.logs.voucher.VoucherModifyLog;
import com.zimblesystems.voucher.model.logs.voucher.VoucherNewLog;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "id_type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = VoucherNewLog.class,    name = "VOUCHERDATA_NEW"),
        @JsonSubTypes.Type(value = VoucherModifyLog.class, name = "VOUCHERDATA_MODIFY"),
        @JsonSubTypes.Type(value = VoucherDeleteLog.class, name = "VOUCHERDATA_DELETE")
})
public abstract class LogMessage {

    private String id;
    private Integer org;
    private String subSystem;
    private String logAction;
    private Boolean reporting;
    private Boolean update;
    private String user;
    private String source;
    private LocalDateTime requestTime;
    private String messageId;
    private List<String> message;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Integer getOrg() { return org; }
    public void setOrg(Integer org) { this.org = org; }

    public String getSubSystem() { return subSystem; }
    public void setSubSystem(String subSystem) { this.subSystem = subSystem; }

    public String getLogAction() { return logAction; }
    public void setLogAction(String logAction) { this.logAction = logAction; }

    public Boolean getReporting() { return reporting; }
    public void setReporting(Boolean reporting) { this.reporting = reporting; }

    public Boolean getUpdate() { return update; }
    public void setUpdate(Boolean update) { this.update = update; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public LocalDateTime getRequestTime() { return requestTime; }
    public void setRequestTime(LocalDateTime requestTime) { this.requestTime = requestTime; }

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public List<String> getMessage() { return message; }
    public void setMessage(List<String> message) { this.message = message; }
}
