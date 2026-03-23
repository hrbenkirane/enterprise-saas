package com.enterprise.inventory.infrastructure.adapter.in;

import com.enterprise.inventory.application.dto.SupplierDTO;
import com.enterprise.inventory.domain.port.in.SupplierUseCase;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.util.List;

@Path("/suppliers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Suppliers", description = "Supplier management endpoints")
public class SupplierResource {

    @Inject
    private SupplierUseCase supplierUseCase;

    @GET
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get all suppliers")
    @APIResponse(responseCode = "200", description = "Suppliers retrieved successfully")
    public Response findAll() {
        List<SupplierDTO> suppliers = supplierUseCase.findAll();
        return Response.ok(suppliers).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get supplier by ID")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Supplier found",
                    content = @Content(schema = @Schema(implementation = SupplierDTO.class))),
            @APIResponse(responseCode = "404", description = "Supplier not found")
    })
    public Response findById(@PathParam("id") Long id) {
        return supplierUseCase.findById(id)
                .map(dto -> Response.ok(dto).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Supplier not found\"}").build());
    }

    @POST
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Create a new supplier")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Supplier created"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response create(SupplierDTO supplierDTO) {
        try {
            SupplierDTO created = supplierUseCase.create(supplierDTO);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Update a supplier")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Supplier updated"),
            @APIResponse(responseCode = "404", description = "Supplier not found")
    })
    public Response update(@PathParam("id") Long id, SupplierDTO supplierDTO) {
        try {
            SupplierDTO updated = supplierUseCase.update(id, supplierDTO);
            return Response.ok(updated).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Delete a supplier")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Supplier deleted"),
            @APIResponse(responseCode = "400", description = "Cannot delete supplier with products"),
            @APIResponse(responseCode = "404", description = "Supplier not found")
    })
    public Response delete(@PathParam("id") Long id) {
        try {
            supplierUseCase.delete(id);
            return Response.noContent().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }
}
