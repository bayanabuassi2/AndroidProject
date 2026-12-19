package edu.birzeit.encs5150.lostfound.api.services;

import edu.birzeit.encs5150.lostfound.api.models.Claim;
import edu.birzeit.encs5150.lostfound.api.models.Report;
import edu.birzeit.encs5150.lostfound.api.repositories.ClaimRepository;
import edu.birzeit.encs5150.lostfound.api.repositories.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ClaimService {

    public static final List<String> STATUSES = Arrays.asList(
            "PENDING", "UNDER_REVIEW", "APPROVED", "REJECTED", "CLOSED");
    public static final List<String> ACTIVE = Arrays.asList("PENDING", "UNDER_REVIEW", "APPROVED");

    @Autowired
    ClaimRepository claimRepository;

    @Autowired
    ReportRepository reportRepository;

    public List<Claim> getAll() {
        return claimRepository.findAll();
    }

    public Optional<Claim> getById(Long id) {
        return claimRepository.findById(id);
    }

    public Claim addClaim(Claim claim) {
        if (claim.getClientRef() == null || claim.getReportClientRef() == null
                || claim.getClaimantEmail() == null) {
            throw new IllegalArgumentException("clientRef, reportClientRef and claimantEmail are required");
        }
        // Same claim sent again: return the saved copy
        Optional<Claim> existing = claimRepository.findByClientRef(claim.getClientRef());
        if (existing.isPresent()) {
            return existing.get();
        }
        Optional<Report> report = reportRepository.findByClientRef(claim.getReportClientRef());
        if (report.isEmpty()) {
            throw new IllegalArgumentException("The report of this claim is not on the server yet");
        }
        if (!"FOUND".equals(report.get().getType())) {
            throw new IllegalArgumentException("Claims are only allowed on FOUND reports");
        }
        if (report.get().getOwnerEmail().equalsIgnoreCase(claim.getClaimantEmail())) {
            throw new IllegalStateException("You cannot claim your own report");
        }
        if (claimRepository.existsByReportClientRefAndClaimantEmailAndStatusIn(
                claim.getReportClientRef(), claim.getClaimantEmail(), ACTIVE)) {
            throw new IllegalStateException("This student already has an active claim on this report");
        }
        if (claim.getStatus() == null || !STATUSES.contains(claim.getStatus())) {
            claim.setStatus("PENDING");
        }
        claim.setId(null);
        claim.setReportId(report.get().getId());
        return claimRepository.save(claim);
    }

    /**
     * Updates the status of a claim (administrator decision).
     * When a claim is APPROVED its report becomes RESOLVED and the other
     * active claims on the same report are rejected.
     */
    public Optional<Claim> updateClaim(Long id, Claim changes) {
        Optional<Claim> found = claimRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        if (changes.getStatus() == null || !STATUSES.contains(changes.getStatus())) {
            throw new IllegalArgumentException("status is not valid");
        }
        Claim claim = found.get();
        claim.setStatus(changes.getStatus());
        claim.setDecisionNote(changes.getDecisionNote());
        claim.setUpdatedAt(changes.getUpdatedAt());
        claimRepository.save(claim);

        if ("APPROVED".equals(claim.getStatus())) {
            Optional<Report> report = reportRepository.findByClientRef(claim.getReportClientRef());
            if (report.isPresent()) {
                report.get().setStatus("RESOLVED");
                report.get().setUpdatedAt(changes.getUpdatedAt());
                reportRepository.save(report.get());
            }
            for (Claim other : claimRepository.findByReportClientRef(claim.getReportClientRef())) {
                if (!other.getId().equals(claim.getId()) && ACTIVE.contains(other.getStatus())) {
                    other.setStatus("REJECTED");
                    other.setDecisionNote("The item was returned to another claimant.");
                    other.setUpdatedAt(changes.getUpdatedAt());
                    claimRepository.save(other);
                }
            }
        }
        return Optional.of(claim);
    }
}
