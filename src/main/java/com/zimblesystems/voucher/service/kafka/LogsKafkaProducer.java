package com.zimblesystems.voucher.service.kafka;

import com.zimblesystems.voucher.model.logs.LogMessage;
import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.MutinyEmitter;
import io.smallrye.reactive.messaging.kafka.Record;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;

@ApplicationScoped
public class LogsKafkaProducer implements LogsKafkaService {

    @Inject
    @Channel("ewallet-log-event")
    MutinyEmitter<Record<String, LogMessage>> emitter;

    @Override
    public Uni<Void> sendMessage(LogMessage logMessage) {
        return emitter.send(Record.of(logMessage.getMessageId(), logMessage));
    }
}
