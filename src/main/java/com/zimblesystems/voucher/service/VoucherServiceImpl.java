package com.zimblesystems.voucher.service;

import com.zimblesystems.voucher.model.dto.CreateVoucherRequest;
import com.zimblesystems.voucher.model.dto.UpdateVoucherRequest;
import com.zimblesystems.voucher.model.dto.VoucherResponse;
import com.zimblesystems.voucher.model.entity.Voucher;
import com.zimblesystems.voucher.model.enums.VoucherStatus;
import com.zimblesystems.voucher.model.logs.logDefinitions.BeforeAfterLogFields;
import com.zimblesystems.voucher.model.logs.voucher.VoucherDeleteLog;
import com.zimblesystems.voucher.model.logs.voucher.VoucherModifyLog;
import com.zimblesystems.voucher.model.logs.voucher.VoucherNewLog;
import com.zimblesystems.voucher.model.logs.voucher.VoucherRptLog;
import com.zimblesystems.voucher.service.kafka.LogsKafkaService;
import io.smallrye.mutiny.Uni;
import io.vertx.core.json.JsonObject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class VoucherServiceImpl implements VoucherService {

    @Inject
    LogsKafkaService logsKafkaService;

    @Override
    public Uni<Response> create(CreateVoucherRequest request) {

        if (request.customerNumber == null || request.customerNumber.isBlank()) {
            return Uni.createFrom().failure(
                    new WebApplicationException("customerNumber is mandatory", 400));
        }
        if (request.amount == null) {
            return Uni.createFrom().failure(
                    new WebApplicationException("amount is mandatory", 400));
        }
        if (request.expiry == null) {
            return Uni.createFrom().failure(
                    new WebApplicationException("expiry is mandatory", 400));
        }

        Voucher voucher = new Voucher();
        voucher.voucherId = (request.voucherId != null && !request.voucherId.isBlank())
                ? request.voucherId.trim()
                : UUID.randomUUID().toString().replace("-", "");
        voucher.customerNumber = request.customerNumber.trim();
        voucher.instrumentNumber = blankToNull(request.instrumentNumber);
        voucher.transactionId = blankToNull(request.transactionId);
        voucher.amount = request.amount;
        voucher.expiry = request.expiry;
        voucher.status = VoucherStatus.ACTIVE;
        voucher.createdAt = Instant.now();
        voucher.updatedAt = voucher.createdAt;

        return voucher.persist()
                .flatMap(saved ->
                        logsKafkaService
                                .sendMessage(buildNewLog((Voucher) saved))
                                .replaceWith(saved)
                )
                .onItem().transform(saved ->
                        Response.status(Response.Status.CREATED)
                                .entity(mapToResponse((Voucher) saved))
                                .build()
                );
    }

    @Override
    public Uni<Response> get(String voucherId) {
        return Voucher.find("voucherId", voucherId).firstResult()
                .onItem().ifNull().failWith(new NotFoundException("Voucher not found"))
                .onItem().transform(v -> Response.ok(mapToResponse((Voucher) v)).build());
    }

    @Override
    public Uni<Response> getAll() {
        return Voucher.findAll().list()
                .onItem().transform(list -> {
                    if (list == null || list.isEmpty()) {
                        return Response.status(Response.Status.NO_CONTENT).build();
                    }
                    List<VoucherResponse> responses = list.stream()
                            .map(v -> mapToResponse((Voucher) v))
                            .toList();
                    return Response.ok(responses).build();
                });
    }

    @Override
    public Uni<Response> update(String voucherId, UpdateVoucherRequest request) {
        if (request.status == null && request.amount == null && request.expiry == null) {
            return Uni.createFrom().failure(
                    new WebApplicationException(
                            "At least one field (status, amount, expiry) must be provided", 400));
        }

        VoucherRptLog rptLog = new VoucherRptLog();

        return Voucher.find("voucherId", voucherId).firstResult()
                .onItem().ifNull().failWith(new NotFoundException("Voucher not found"))
                .flatMap(v -> {
                    applyUpdate((Voucher) v, request, rptLog);
                    return v.update().map(ignored -> v);
                })
                .flatMap(v ->
                        logsKafkaService
                                .sendMessage(buildModifyLog((Voucher) v, rptLog))
                                .replaceWith(v)
                )
                .onItem().transform(v -> Response.ok(mapToResponse((Voucher) v)).build());
    }

    @Override
    public Uni<Response> delete(String voucherId) {
        return Voucher.find("voucherId", voucherId).firstResult()
                .onItem().ifNull().failWith(new NotFoundException("Voucher not found"))
                .flatMap(v -> v.delete().replaceWith(v))
                .flatMap(v ->
                        logsKafkaService
                                .sendMessage(buildDeleteLog((Voucher) v))
                                .replaceWith(v)
                )
                .onItem().transform(v ->
                        Response.ok(new JsonObject()
                                .put("message", "Voucher deleted successfully")
                                .put("voucherId", ((Voucher) v).voucherId))
                                .build());
    }

    // ── mapping ───────────────────────────────────────────────────────────────

    private VoucherResponse mapToResponse(Voucher voucher) {
        VoucherResponse r = new VoucherResponse();
        r.voucherId = voucher.voucherId;
        r.customerNumber = voucher.customerNumber;
        r.instrumentNumber = voucher.instrumentNumber;
        r.transactionId = voucher.transactionId;
        r.amount = voucher.amount;
        r.expiry = voucher.expiry;
        r.status = voucher.status != null ? voucher.status.name() : null;
        r.createdAt = voucher.createdAt != null
                ? DateTimeFormatter.ISO_INSTANT.format(voucher.createdAt) : null;
        r.updatedAt = voucher.updatedAt != null
                ? DateTimeFormatter.ISO_INSTANT.format(voucher.updatedAt) : null;
        return r;
    }

    // ── log builders ──────────────────────────────────────────────────────────

    private VoucherNewLog buildNewLog(Voucher voucher) {
        VoucherNewLog log = new VoucherNewLog();
        log.setId(voucher.voucherId);
        log.setUpdate(false);
        log.setReporting(true);
        log.setLogAction("ADD");
        log.setMessageId(UUID.randomUUID().toString());
        log.setRequestTime(LocalDateTime.now());
        log.setVoucherDataRequest(voucher);
        return log;
    }

    private VoucherModifyLog buildModifyLog(Voucher voucher, VoucherRptLog rptLog) {
        VoucherModifyLog log = new VoucherModifyLog();
        log.setId(voucher.voucherId);
        log.setUpdate(true);
        log.setReporting(true);
        log.setLogAction("UPDATE");
        log.setMessageId(UUID.randomUUID().toString());
        log.setRequestTime(LocalDateTime.now());
        log.setVoucherDataRequest(voucher);
        log.setVoucherDataRptLog(rptLog);
        return log;
    }

    private VoucherDeleteLog buildDeleteLog(Voucher voucher) {
        VoucherDeleteLog log = new VoucherDeleteLog();
        log.setId(voucher.voucherId);
        log.setUpdate(false);
        log.setReporting(true);
        log.setLogAction("DELETE");
        log.setMessageId(UUID.randomUUID().toString());
        log.setRequestTime(LocalDateTime.now());
        log.setVoucherDataRequest(voucher);
        return log;
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private void applyUpdate(Voucher voucher, UpdateVoucherRequest request, VoucherRptLog rptLog) {
        if (request.status != null) {
            BeforeAfterLogFields f = new BeforeAfterLogFields();
            f.setBeforeValue(voucher.status != null ? voucher.status.name() : null);
            f.setAfterValue(request.status.name());
            rptLog.status = f;
            voucher.status = request.status;
        }
        if (request.amount != null) {
            BeforeAfterLogFields f = new BeforeAfterLogFields();
            f.setBeforeValue(voucher.amount);
            f.setAfterValue(request.amount);
            rptLog.amount = f;
            voucher.amount = request.amount;
        }
        if (request.expiry != null) {
            BeforeAfterLogFields f = new BeforeAfterLogFields();
            f.setBeforeValue(voucher.expiry != null ? voucher.expiry.toString() : null);
            f.setAfterValue(request.expiry.toString());
            rptLog.expiry = f;
            voucher.expiry = request.expiry;
        }
        voucher.updatedAt = Instant.now();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
