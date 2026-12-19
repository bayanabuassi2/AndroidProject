package edu.birzeit.encs5150.lostfound.model;

/** One row of the SyncQueue table: a local change that still has to reach the server. */
public class SyncItem {

    public static final String TYPE_REPORT = "REPORT";
    public static final String TYPE_CLAIM = "CLAIM";
    public static final String TYPE_CATEGORY = "CATEGORY";
    public static final String TYPE_LOCATION = "LOCATION";

    public static final String OP_CREATE = "CREATE";
    public static final String OP_UPDATE = "UPDATE";

    // SyncQueue.SyncStatus and the SyncStatus column of Report, Claim, ...
    public static final String PENDING = "PENDING_SYNC";
    public static final String SYNCED = "SYNCED";
    public static final String FAILED = "SYNC_FAILED";

    private long id;
    private String recordType;
    private long recordId;
    private String operation;
    private String createdAt;
    private String syncStatus;
    private String lastError;

    public SyncItem() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    public long getRecordId() { return recordId; }
    public void setRecordId(long recordId) { this.recordId = recordId; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
}
