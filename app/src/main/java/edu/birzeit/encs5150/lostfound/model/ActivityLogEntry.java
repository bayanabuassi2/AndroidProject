package edu.birzeit.encs5150.lostfound.model;

/** One row of the ActivityLog table. */
public class ActivityLogEntry {

    private long id;
    private long userId;
    private String actionType;
    private long relatedRecordId;
    private String actionDate;
    private String details;
    private String userName;   // joined

    public ActivityLogEntry() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public long getRelatedRecordId() { return relatedRecordId; }
    public void setRelatedRecordId(long relatedRecordId) { this.relatedRecordId = relatedRecordId; }

    public String getActionDate() { return actionDate; }
    public void setActionDate(String actionDate) { this.actionDate = actionDate; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
