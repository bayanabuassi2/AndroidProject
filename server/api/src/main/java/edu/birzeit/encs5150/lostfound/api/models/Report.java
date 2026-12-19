package edu.birzeit.encs5150.lostfound.api.models;

import jakarta.persistence.*;

/**
 * A lost or found report sent by the Android app.
 * clientRef is the unique id the phone gives the report, so sending the
 * same report twice (for example after a timeout) never makes a duplicate.
 */
@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String clientRef;

    @Column(nullable = false, length = 120)
    private String ownerEmail;

    @Column(length = 120)
    private String ownerName;

    @Column(nullable = false, length = 10)
    private String type;            // LOST or FOUND

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 60)
    private String categoryName;

    @Column(length = 80)
    private String locationName;

    @Column(length = 2000)
    private String description;

    @Column(length = 10)
    private String itemDate;        // yyyy-MM-dd

    @Column(length = 5)
    private String itemTime;        // HH:mm, optional

    @Column(length = 20)
    private String contactPreference;

    @Column(nullable = false, length = 20)
    private String status;

    private Boolean hasPhoto = false;

    @Column(length = 19)
    private String createdAt;

    @Column(length = 19)
    private String updatedAt;

    public Report() {
        super();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClientRef() { return clientRef; }
    public void setClientRef(String clientRef) { this.clientRef = clientRef; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getItemDate() { return itemDate; }
    public void setItemDate(String itemDate) { this.itemDate = itemDate; }

    public String getItemTime() { return itemTime; }
    public void setItemTime(String itemTime) { this.itemTime = itemTime; }

    public String getContactPreference() { return contactPreference; }
    public void setContactPreference(String contactPreference) { this.contactPreference = contactPreference; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getHasPhoto() { return hasPhoto; }
    public void setHasPhoto(Boolean hasPhoto) { this.hasPhoto = hasPhoto; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
