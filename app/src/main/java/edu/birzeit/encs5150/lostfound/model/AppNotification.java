package edu.birzeit.encs5150.lostfound.model;

/** One row of the Notification table (named AppNotification to avoid android.app.Notification). */
public class AppNotification {

    private long id;
    private long userId;
    private String message;
    private String createdAt;
    private boolean read;
    private long relatedReportId;   // 0 = none

    public AppNotification() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public long getRelatedReportId() { return relatedReportId; }
    public void setRelatedReportId(long relatedReportId) { this.relatedReportId = relatedReportId; }
}
