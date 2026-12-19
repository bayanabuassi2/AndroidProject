package edu.birzeit.encs5150.lostfound.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * A claim on a FOUND report.
 * privateDetail is WRITE_ONLY: the server accepts it in a request body but
 * never sends it back in a response, so it is never shown publicly.
 */
@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String clientRef;

    @Column(nullable = false, length = 64)
    private String reportClientRef;

    private Long reportId;

    @Column(nullable = false, length = 120)
    private String claimantEmail;

    @Column(length = 120)
    private String claimantName;

    @Column(length = 1000)
    private String explanation;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(length = 500)
    private String privateDetail;

    @Column(nullable = false, length = 20)
    private String status;          // PENDING, UNDER_REVIEW, APPROVED, REJECTED, CLOSED

    @Column(length = 19)
    private String submittedAt;

    @Column(length = 500)
    private String decisionNote;

    @Column(length = 19)
    private String updatedAt;

    public Claim() {
        super();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClientRef() { return clientRef; }
    public void setClientRef(String clientRef) { this.clientRef = clientRef; }

    public String getReportClientRef() { return reportClientRef; }
    public void setReportClientRef(String reportClientRef) { this.reportClientRef = reportClientRef; }

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }

    public String getClaimantEmail() { return claimantEmail; }
    public void setClaimantEmail(String claimantEmail) { this.claimantEmail = claimantEmail; }

    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }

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
}
