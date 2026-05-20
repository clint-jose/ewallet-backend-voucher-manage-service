package com.zimblesystems.voucher.service.kafka;

import com.zimblesystems.voucher.model.logs.LogMessage;
import io.smallrye.mutiny.Uni;

public interface LogsKafkaService {

    Uni<Void> sendMessage(LogMessage logMessage);
}
