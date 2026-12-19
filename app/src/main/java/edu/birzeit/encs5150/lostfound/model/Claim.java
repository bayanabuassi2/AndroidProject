package edu.birzeit.encs5150.lostfound.model;

/** One row of the Claim table, plus joined names for the screens. */
public class Claim {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_UNDER_REVIEW = "UNDER_REVIEW";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_CLOSED = "CLOSED";

    private long id;
    private long reportId;
    private long claimantId;
    private String explanation;
    private String privateDetail;   // never shown in public screens
    private String status;
    private String submittedAt;
    private String decisionNote;
    private String updatedAt;
    private String clientRef;
    private long serverId;
    private String syncStatus;

    // Joined values
    private String reportTitle;
    private String reportStatus;
    private String claimantName;
    private String claimantEmail;
    private String claimantStudentNumber;

    public Claim() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getReportId() { return reportId; }
    public void setReportId(long reportId) { this.reportId = reportId; }

    public long getClaimantId() { return claimantId; }
    public void setClaimantId(long claimantId) { this.claimantId = claimantId; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getPrivateDetail() { return privateDetail; }
    public void setPrivateDetail(String privateDetail) { this.privateDetail = privateDetail; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }

    public String getDecisionNote() { return decisionNote; }
    public void setDecisionNote(String decisionNote) { this.decisionNote = decisionNote; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getClientRef() { return clientRef; }
    public void setClientRef(String clientRef) { this.clientRef = clientRef; }

    public long getServerId() { return serverId; }
    public void setServerId(long serverId) { this.serverId = serverId; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getReportTitle() { return reportTitle; }
    public void setReportTitle(String reportTitle) { this.reportTitle = reportTitle; }

    public String getReportStatus() { return reportStatus; }
    public void setReportStatus(String reportStatus) { this.reportStatus = reportStatus; }

    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }

    public String getClaimantEmail() { return claimantEmail; }
    public void setClaimantEmail(String claimantEmail) { this.claimantEmail = claimantEmail; }

    public String getClaimantStudentNumber() { return claimantStudentNumber; }
    public void setClaimantStudentNumber(String claimantStudentNumber) { this.claimantStudentNumber = claimantStudentNumber; }

    /** Pending, Under Review and Approved claims are "active". */
    public boolean isActive() {
        return STATUS_PENDING.equals(status) || STATUS_UNDER_REVIEW.equals(status)
                || STATUS_APPROVED.equals(status);
    }
}
