package com.enterprise.inventory.infrastructure.adapter.in;

import com.enterprise.inventory.application.dto.ProductDTO;
import com.enterprise.inventory.domain.port.in.ProductUseCase;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.util.List;

@Path("/export")
@Tag(name = "Export", description = "Data export endpoints")
public class ExportResource {

    @Inject
    private ProductUseCase productUseCase;

    @GET
    @Path("/csv")
    @Produces("text/csv")
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Export products as CSV")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "CSV file generated")
    })
    public Response exportCsv() {
        List<ProductDTO> products = productUseCase.exportAll();

        StringBuilder csv = new StringBuilder();
        csv.append("ID,Name,Description,SKU,Price,Quantity,Category,Supplier,CreatedAt,UpdatedAt\n");

        for (ProductDTO p : products) {
            csv.append(escapeCsv(p.id()))
                    .append(",").append(escapeCsv(p.name()))
                    .append(",").append(escapeCsv(p.description()))
                    .append(",").append(escapeCsv(p.sku()))
                    .append(",").append(escapeCsv(p.price()))
                    .append(",").append(escapeCsv(p.quantity()))
                    .append(",").append(escapeCsv(p.categoryName()))
                    .append(",").append(escapeCsv(p.supplierName()))
                    .append(",").append(escapeCsv(p.createdAt()))
                    .append(",").append(escapeCsv(p.updatedAt()))
                    .append("\n");
        }

        return Response.ok(csv.toString())
                .header("Content-Disposition", "attachment; filename=\"products.csv\"")
                .build();
    }

    @GET
    @Path("/pdf")
    @Produces("application/pdf")
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Export products as PDF")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "PDF file generated")
    })
    public Response exportPdf() {
        List<ProductDTO> products = productUseCase.exportAll();

        StringBuilder content = new StringBuilder();
        content.append("PRODUCT INVENTORY REPORT\n");
        content.append("========================\n\n");
        content.append(String.format("Total Products: %d\n\n", products.size()));
        content.append(String.format("%-6s %-25s %-15s %10s %8s %-20s\n",
                "ID", "Name", "SKU", "Price", "Qty", "Category"));
        content.append("-".repeat(90)).append("\n");

        for (ProductDTO p : products) {
            content.append(String.format("%-6s %-25s %-15s %10s %8d %-20s\n",
                    p.id() != null ? p.id() : "",
                    truncate(p.name(), 25),
                    truncate(p.sku(), 15),
                    p.price() != null ? p.price().toString() : "",
                    p.quantity(),
                    truncate(p.categoryName(), 20)));
        }

        return Response.ok(content.toString().getBytes())
                .header("Content-Disposition", "attachment; filename=\"products.pdf\"")
                .type("application/pdf")
                .build();
    }

    private String escapeCsv(Object value) {
        if (value == null) return "";
        String str = value.toString();
        if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
            return "\"" + str.replace("\"", "\"\"") + "\"";
        }
        return str;
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return "";
        return value.length() > maxLength ? value.substring(0, maxLength - 3) + "..." : value;
    }
}
