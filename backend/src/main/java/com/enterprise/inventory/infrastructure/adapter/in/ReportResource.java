package com.enterprise.inventory.infrastructure.adapter.in;

import com.enterprise.inventory.application.dto.ReportDTO;
import com.enterprise.inventory.domain.port.in.ReportUseCase;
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

@Path("/reports")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Reports", description = "Inventory reporting endpoints")
public class ReportResource {

    @Inject
    private ReportUseCase reportUseCase;

    @GET
    @Path("/summary")
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get inventory summary", description = "Returns overall inventory statistics")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Summary retrieved",
                    content = @Content(schema = @Schema(implementation = ReportDTO.InventorySummary.class)))
    })
    public Response getInventorySummary() {
        ReportDTO.InventorySummary summary = reportUseCase.getInventorySummary();
        return Response.ok(summary).build();
    }

    @GET
    @Path("/low-stock")
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Get low stock report", description = "Returns products with stock below threshold")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Low stock items retrieved")
    })
    public Response getLowStockReport(
            @QueryParam("threshold") @DefaultValue("10") int threshold) {
        List<ReportDTO.LowStockItem> items = reportUseCase.getLowStockReport(threshold);
        return Response.ok(items).build();
    }

    @GET
    @Path("/category-distribution")
    @RolesAllowed({"ADMIN", "USER", "VIEWER"})
    @Operation(summary = "Get category distribution", description = "Returns product count and value by category")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Category distribution retrieved")
    })
    public Response getCategoryDistribution() {
        List<ReportDTO.CategoryDistribution> distribution = reportUseCase.getCategoryDistribution();
        return Response.ok(distribution).build();
    }

    @GET
    @Path("/suppliers")
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Get supplier report", description = "Returns product count and value by supplier")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Supplier report retrieved")
    })
    public Response getSupplierReport() {
        List<ReportDTO.SupplierReport> report = reportUseCase.getSupplierReport();
        return Response.ok(report).build();
    }
}
