package com.zimblesystems.voucher.resource;

import com.zimblesystems.voucher.model.dto.CreateVoucherRequest;
import com.zimblesystems.voucher.model.dto.UpdateVoucherRequest;
import com.zimblesystems.voucher.model.dto.VoucherResponse;
import com.zimblesystems.voucher.service.VoucherService;
import io.smallrye.mutiny.Uni;
import io.vertx.core.json.JsonObject;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

@Path("/api/v1/e-wallet/voucher")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class VoucherResource {

    @Inject
    VoucherService service;

    @POST
    @Operation(
            operationId = "createVoucher",
            summary = "Create Voucher",
            description = "Creates a new voucher. voucherId is auto-generated if not provided."
    )
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Voucher created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = VoucherResponse.class))),
            @APIResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)),
            @APIResponse(responseCode = "500", description = "Server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON))
    })
    public Uni<Response> create(@Valid CreateVoucherRequest request) {
        return service.create(request)
                .onFailure().recoverWithItem(t ->
                        Response.status(Response.Status.BAD_REQUEST)
                                .entity(new JsonObject().put("message", t.getMessage()))
                                .build());
    }

    @GET
    @Path("/{voucherId}")
    @Operation(
            operationId = "getVoucherById",
            summary = "Get voucher by ID",
            description = "Fetches a single voucher by its voucherId"
    )
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Voucher retrieved",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = VoucherResponse.class))),
            @APIResponse(responseCode = "404", description = "Voucher not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)),
            @APIResponse(responseCode = "400", description = "Error occurred",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON))
    })
    public Uni<Response> get(@PathParam("voucherId") String voucherId) {
        return service.get(voucherId)
                .onFailure().recoverWithItem(t -> {
                    if (t instanceof NotFoundException) {
                        return Response.status(Response.Status.NOT_FOUND)
                                .entity(new JsonObject().put("message", t.getMessage()))
                                .build();
                    }
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity(new JsonObject().put("message", t.getMessage()))
                            .build();
                });
    }

    @GET
    @Operation(
            operationId = "getAllVouchers",
            summary = "Get all vouchers",
            description = "Returns all voucher records"
    )
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Vouchers retrieved",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = VoucherResponse.class))),
            @APIResponse(responseCode = "204", description = "No vouchers found")
    })
    public Uni<Response> getAll() {
        return service.getAll()
                .onFailure().recoverWithItem(t ->
                        Response.status(Response.Status.BAD_REQUEST)
                                .entity(new JsonObject().put("message", t.getMessage()))
                                .build());
    }

    @PATCH
    @Path("/{voucherId}")
    @Operation(
            operationId = "updateVoucher",
            summary = "Update voucher",
            description = "Partially updates a voucher — any combination of status, amount, and expiry"
    )
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Voucher updated",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = VoucherResponse.class))),
            @APIResponse(responseCode = "404", description = "Voucher not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)),
            @APIResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON))
    })
    public Uni<Response> update(@PathParam("voucherId") String voucherId,
                                @Valid UpdateVoucherRequest request) {
        return service.update(voucherId, request)
                .onFailure().recoverWithItem(t -> {
                    if (t instanceof NotFoundException) {
                        return Response.status(Response.Status.NOT_FOUND)
                                .entity(new JsonObject().put("message", t.getMessage()))
                                .build();
                    }
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity(new JsonObject().put("message", t.getMessage()))
                            .build();
                });
    }

    @DELETE
    @Path("/{voucherId}")
    @Operation(
            operationId = "deleteVoucher",
            summary = "Delete voucher",
            description = "Permanently deletes a voucher by voucherId"
    )
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Voucher deleted",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)),
            @APIResponse(responseCode = "404", description = "Voucher not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)),
            @APIResponse(responseCode = "400", description = "Error occurred",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON))
    })
    public Uni<Response> delete(@PathParam("voucherId") String voucherId) {
        return service.delete(voucherId)
                .onFailure().recoverWithItem(t -> {
                    if (t instanceof NotFoundException) {
                        return Response.status(Response.Status.NOT_FOUND)
                                .entity(new JsonObject().put("message", t.getMessage()))
                                .build();
                    }
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity(new JsonObject().put("message", t.getMessage()))
                            .build();
                });
    }
}
