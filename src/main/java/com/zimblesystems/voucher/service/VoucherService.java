package com.zimblesystems.voucher.service;

import com.zimblesystems.voucher.model.dto.CreateVoucherRequest;
import com.zimblesystems.voucher.model.dto.UpdateVoucherRequest;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.core.Response;

public interface VoucherService {

    Uni<Response> create(CreateVoucherRequest request);

    Uni<Response> get(String voucherId);

    Uni<Response> getAll();

    Uni<Response> update(String voucherId, UpdateVoucherRequest request);

    Uni<Response> delete(String voucherId);
}
