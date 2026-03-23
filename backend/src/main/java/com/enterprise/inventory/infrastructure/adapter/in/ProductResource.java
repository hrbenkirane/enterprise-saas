package com.enterprise.inventory.infrastructure.adapter.in;

import com.enterprise.inventory.application.dto.BatchImportResult;
import com.enterprise.inventory.application.dto.PageResponse;
import com.enterprise.inventory.application.dto.ProductDTO;
import com.enterprise.inventory.domain.port.in.ProductUseCase;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.util.List;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Products", description = "Product inventory management endpoints")
public class ProductResource {

    @Inject
    private ProductUseCase productUseCase;

    @GET
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get all products", description = "Returns a paginated list of products")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PageResponse.class)))
    })
    public Response findAll(
            @Parameter(description = "Page number (0-based)") @QueryParam("page") @DefaultValue("0") int page,
            @Parameter(description = "Page size") @QueryParam("size") @DefaultValue("20") int size) {
        PageResponse<ProductDTO> response = productUseCase.findAll(page, size);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get product by ID")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Product found",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
            @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response findById(@Parameter(description = "Product ID") @PathParam("id") Long id) {
        return productUseCase.findById(id)
                .map(dto -> Response.ok(dto).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Product not found\"}").build());
    }

    @POST
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Create a new product")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Product created",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response create(ProductDTO productDTO) {
        try {
            ProductDTO created = productUseCase.create(productDTO);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Update an existing product")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Product updated",
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
            @APIResponse(responseCode = "400", description = "Invalid input"),
            @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response update(@PathParam("id") Long id, ProductDTO productDTO) {
        try {
            ProductDTO updated = productUseCase.update(id, productDTO);
            return Response.ok(updated).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Delete a product")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Product deleted"),
            @APIResponse(responseCode = "404", description = "Product not found")
    })
    public Response delete(@PathParam("id") Long id) {
        try {
            productUseCase.delete(id);
            return Response.noContent().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @GET
    @Path("/search")
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Search products by name")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Search results",
                    content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = ProductDTO.class)))
    })
    public Response searchByName(
            @Parameter(description = "Search query") @QueryParam("name") String name) {
        if (name == null || name.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Search query 'name' is required\"}").build();
        }
        List<ProductDTO> results = productUseCase.searchByName(name);
        return Response.ok(results).build();
    }

    @POST
    @Path("/import")
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Batch import products", description = "Import multiple products at once")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Import completed",
                    content = @Content(schema = @Schema(implementation = BatchImportResult.class)))
    })
    public Response importBatch(List<ProductDTO> products) {
        BatchImportResult result = productUseCase.importBatch(products);
        return Response.ok(result).build();
    }

    @GET
    @Path("/export")
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Export all products as JSON")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "All products exported",
                    content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = ProductDTO.class)))
    })
    public Response exportAll() {
        List<ProductDTO> products = productUseCase.exportAll();
        return Response.ok(products).build();
    }
}
