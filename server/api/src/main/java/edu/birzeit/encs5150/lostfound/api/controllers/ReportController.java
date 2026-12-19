package edu.birzeit.encs5150.lostfound.api.controllers;

import edu.birzeit.encs5150.lostfound.api.models.Report;
import edu.birzeit.encs5150.lostfound.api.services.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    ReportService service;

    // GET /api/reports            all reports, newest first
    // GET /api/reports?type=LOST  only one type
    @GetMapping
    public List<Report> getAllReports(@RequestParam(required = false) String type) {
        return service.getAll(type);
    }

    // GET /api/reports/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Report> getReport(@PathVariable Long id) {
        Optional<Report> report = service.getById(id);
        if (report.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(report.get());
    }

    // POST /api/reports   body: one report as JSON
    @PostMapping
    public Report addReport(@RequestBody Report report) {
        return service.addReport(report);
    }

    // PUT /api/reports/{id}   body: the report with its new values
    @PutMapping("/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable Long id, @RequestBody Report report) {
        Optional<Report> updated = service.updateReport(id, report);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated.get());
    }

    // DELETE /api/reports/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteReport(@PathVariable Long id) {
        if (!service.deleteReport(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(true);
    }
}
