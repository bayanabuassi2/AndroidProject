package edu.birzeit.encs5150.lostfound.model;

/** One row of the SavedSearch table: a search the user wants to run again later. */
public class SavedSearch {

    private long id;
    private long userId;
    private String name;
    private String reportType;   // LOST, FOUND or null for both
    private long categoryId;     // 0 = any
    private long locationId;     // 0 = any
    private String keyword;
    private String createdAt;

    public SavedSearch() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }

    public long getLocationId() { return locationId; }
    public void setLocationId(long locationId) { this.locationId = locationId; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
