package com.enterprise.inventory.domain.port.in;

import com.enterprise.inventory.application.dto.ReportDTO;
import java.util.List;

public interface ReportUseCase {
    ReportDTO.InventorySummary getInventorySummary();
    List<ReportDTO.LowStockItem> getLowStockReport(int threshold);
    List<ReportDTO.CategoryDistribution> getCategoryDistribution();
    List<ReportDTO.SupplierReport> getSupplierReport();
}
