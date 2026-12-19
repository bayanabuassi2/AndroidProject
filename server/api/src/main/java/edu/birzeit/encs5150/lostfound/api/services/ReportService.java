package edu.birzeit.encs5150.lostfound.api.services;

import edu.birzeit.encs5150.lostfound.api.models.Report;
import edu.birzeit.encs5150.lostfound.api.repositories.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ReportService {

    public static final List<String> TYPES = Arrays.asList("LOST", "FOUND");
    public static final List<String> STATUSES = Arrays.asList(
            "PENDING", "APPROVED", "REJECTED", "RESOLVED", "CLOSED", "WITHDRAWN");

    @Autowired
    ReportRepository reportRepository;

    public List<Report> getAll(String type) {
        if (type != null && !type.isEmpty()) {
            return reportRepository.findByTypeOrderByCreatedAtDesc(type.toUpperCase());
        }
        return reportRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Report> getById(Long id) {
        return reportRepository.findById(id);
    }

    /**
     * Saves a new report. If a report with the same clientRef was already
     * received, the saved one is returned instead of making a duplicate.
     */
    public Report addReport(Report report) {
        validate(report);
        Optional<Report> existing = reportRepository.findByClientRef(report.getClientRef());
        if (existing.isPresent()) {
            return existing.get();
        }
        report.setId(null);
        return reportRepository.save(report);
    }

    public Optional<Report> updateReport(Long id, Report changes) {
        Optional<Report> found = reportRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        validate(changes);
        Report report = found.get();
        report.setTitle(changes.getTitle());
        report.setType(changes.getType());
        report.setCategoryName(changes.getCategoryName());
        report.setLocationName(changes.getLocationName());
        report.setDescription(changes.getDescription());
        report.setItemDate(changes.getItemDate());
        report.setItemTime(changes.getItemTime());
        report.setContactPreference(changes.getContactPreference());
        report.setStatus(changes.getStatus());
        report.setHasPhoto(changes.getHasPhoto());
        report.setUpdatedAt(changes.getUpdatedAt());
        return Optional.of(reportRepository.save(report));
    }

    public boolean deleteReport(Long id) {
        if (!reportRepository.existsById(id)) {
            return false;
        }
        reportRepository.deleteById(id);
        return true;
    }

    private void validate(Report report) {
        if (report.getClientRef() == null || report.getClientRef().isEmpty()) {
            throw new IllegalArgumentException("clientRef is required");
        }
        if (report.getOwnerEmail() == null || report.getOwnerEmail().isEmpty()) {
            throw new IllegalArgumentException("ownerEmail is required");
        }
        if (report.getTitle() == null || report.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("title is required");
        }
        if (report.getType() == null || !TYPES.contains(report.getType())) {
            throw new IllegalArgumentException("type must be LOST or FOUND");
        }
        if (report.getStatus() == null || !STATUSES.contains(report.getStatus())) {
            throw new IllegalArgumentException("status is not valid");
        }
    }
}
