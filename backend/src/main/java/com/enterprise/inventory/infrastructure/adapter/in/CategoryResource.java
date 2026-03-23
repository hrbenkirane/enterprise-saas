package com.enterprise.inventory.infrastructure.adapter.in;

import com.enterprise.inventory.application.dto.CategoryDTO;
import com.enterprise.inventory.domain.port.in.CategoryUseCase;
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

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Categories", description = "Product category management endpoints")
public class CategoryResource {

    @Inject
    private CategoryUseCase categoryUseCase;

    @GET
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get all categories")
    @APIResponse(responseCode = "200", description = "Categories retrieved successfully")
    public Response findAll() {
        List<CategoryDTO> categories = categoryUseCase.findAll();
        return Response.ok(categories).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get category by ID")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Category found",
                    content = @Content(schema = @Schema(implementation = CategoryDTO.class))),
            @APIResponse(responseCode = "404", description = "Category not found")
    })
    public Response findById(@PathParam("id") Long id) {
        return categoryUseCase.findById(id)
                .map(dto -> Response.ok(dto).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Category not found\"}").build());
    }

    @POST
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Create a new category")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Category created"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response create(CategoryDTO categoryDTO) {
        try {
            CategoryDTO created = categoryUseCase.create(categoryDTO);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Update a category")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Category updated"),
            @APIResponse(responseCode = "404", description = "Category not found")
    })
    public Response update(@PathParam("id") Long id, CategoryDTO categoryDTO) {
        try {
            CategoryDTO updated = categoryUseCase.update(id, categoryDTO);
            return Response.ok(updated).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"ADMIN"})
    @Operation(summary = "Delete a category")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Category deleted"),
            @APIResponse(responseCode = "400", description = "Cannot delete category with products"),
            @APIResponse(responseCode = "404", description = "Category not found")
    })
    public Response delete(@PathParam("id") Long id) {
        try {
            categoryUseCase.delete(id);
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
