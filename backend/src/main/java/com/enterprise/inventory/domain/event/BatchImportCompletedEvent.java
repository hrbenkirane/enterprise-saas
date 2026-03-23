package com.enterprise.inventory.domain.event;

import java.time.Instant;

/**
 * Emitted when a batch import of products completes, regardless of whether all
 * items succeeded or some failed.
 */
public class BatchImportCompletedEvent extends DomainEvent {

    public static final String TYPE = "BatchImportCompleted";

    private final int totalItems;
    private final int successCount;
    private final int failureCount;
    private final String initiatedBy;

    /**
     * Creates a new {@code BatchImportCompletedEvent}.
     *
     * @param totalItems   total number of items in the import batch
     * @param successCount number of items that were imported successfully
     * @param failureCount number of items that failed to import
     * @param initiatedBy  the user or system principal that triggered the import
     */
    public BatchImportCompletedEvent(int totalItems, int successCount,
                                     int failureCount, String initiatedBy) {
        super(TYPE);
        this.totalItems = totalItems;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.initiatedBy = initiatedBy;
    }

    /**
     * Rehydration constructor used during deserialization.
     */
    public BatchImportCompletedEvent(String id, Instant timestamp,
                                     int totalItems, int successCount,
                                     int failureCount, String initiatedBy) {
        super(id, timestamp, TYPE);
        this.totalItems = totalItems;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.initiatedBy = initiatedBy;
    }

    public int getTotalItems() { return totalItems; }
    public int getSuccessCount() { return successCount; }
    public int getFailureCount() { return failureCount; }
    public String getInitiatedBy() { return initiatedBy; }

    /**
     * Returns {@code true} if every item in the batch was imported without
     * errors.
     */
    public boolean isFullySuccessful() {
        return failureCount == 0;
    }

    @Override
    public String toString() {
        return "BatchImportCompletedEvent{totalItems=" + totalItems
                + ", successCount=" + successCount
                + ", failureCount=" + failureCount
                + ", initiatedBy='" + initiatedBy + '\''
                + '}';
    }
}
