package edu.birzeit.encs5150.lostfound.model;

/** One row of the Report table, plus a few joined names used by the screens. */
public class Report {

    public static final String TYPE_LOST = "LOST";
    public static final String TYPE_FOUND = "FOUND";

    // Report status
    public static final String STATUS_PENDING = "PENDING";       // waiting for admin approval
    public static final String STATUS_APPROVED = "APPROVED";     // public and open
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_RESOLVED = "RESOLVED";     // item returned
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_WITHDRAWN = "WITHDRAWN";   // withdrawn by its owner

    // How the owner wants to be contacted
    public static final String CONTACT_IN_APP = "IN_APP";
    public static final String CONTACT_PHONE = "PHONE";
    public static final String CONTACT_EMAIL = "EMAIL";

    private long id;
    private long userId;
    private String type;
    private String title;
    private long categoryId;
    private String description;
    private String itemDate;       // yyyy-MM-dd
    private String itemTime;       // HH:mm or null
    private long locationId;
    private String imagePath;      // file in the app's private folder, or null
    private String contactPreference;
    private String status;
    private String createdAt;
    private String updatedAt;
    private String clientRef;      // unique id sent to the server
    private long serverId;         // 0 until the server saves it
    private String syncStatus;

    // Filled by JOIN queries (not columns of Report)
    private String categoryName;
    private String locationName;
    private String ownerFirstName;
    private String ownerLastName;
    private String ownerEmail;

    public Report() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getItemDate() { return itemDate; }
    public void setItemDate(String itemDate) { this.itemDate = itemDate; }

    public String getItemTime() { return itemTime; }
    public void setItemTime(String itemTime) { this.itemTime = itemTime; }

    public long getLocationId() { return locationId; }
    public void setLocationId(long locationId) { this.locationId = locationId; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getContactPreference() { return contactPreference; }
    public void setContactPreference(String contactPreference) { this.contactPreference = contactPreference; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getClientRef() { return clientRef; }
    public void setClientRef(String clientRef) { this.clientRef = clientRef; }

    public long getServerId() { return serverId; }
    public void setServerId(long serverId) { this.serverId = serverId; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getOwnerFirstName() { return ownerFirstName; }
    public void setOwnerFirstName(String ownerFirstName) { this.ownerFirstName = ownerFirstName; }

    public String getOwnerLastName() { return ownerLastName; }
    public void setOwnerLastName(String ownerLastName) { this.ownerLastName = ownerLastName; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public boolean isLost() { return TYPE_LOST.equals(type); }

    public boolean isFound() { return TYPE_FOUND.equals(type); }

    /** Readable reference shown to users, for example LF-00012. */
    public String getReference() { return String.format(java.util.Locale.US, "LF-%05d", id); }

    /** The owner may edit or withdraw only while the report is pending or open. */
    public boolean canOwnerChange() {
        return STATUS_PENDING.equals(status) || STATUS_APPROVED.equals(status);
    }
}
