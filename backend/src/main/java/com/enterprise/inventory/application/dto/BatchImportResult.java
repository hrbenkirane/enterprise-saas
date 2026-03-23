package com.enterprise.inventory.application.dto;

import java.util.List;

public record BatchImportResult(
        int totalRows,
        int successCount,
        int failureCount,
        List<String> errors
) {}
