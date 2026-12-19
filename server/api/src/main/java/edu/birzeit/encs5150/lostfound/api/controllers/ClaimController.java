package edu.birzeit.encs5150.lostfound.api.controllers;

import edu.birzeit.encs5150.lostfound.api.models.Claim;
import edu.birzeit.encs5150.lostfound.api.services.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    @Autowired
    ClaimService service;

    // GET /api/claims   (privateDetail is never included in the response)
    @GetMapping
    public List<Claim> getAllClaims() {
        return service.getAll();
    }

    // GET /api/claims/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Claim> getClaim(@PathVariable Long id) {
        Optional<Claim> claim = service.getById(id);
        if (claim.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(claim.get());
    }

    // POST /api/claims   body: one claim as JSON
    @PostMapping
    public Claim addClaim(@RequestBody Claim claim) {
        return service.addClaim(claim);
    }

    // PUT /api/claims/{id}   body: {"status":"APPROVED","decisionNote":"...","updatedAt":"..."}
    @PutMapping("/{id}")
    public ResponseEntity<Claim> updateClaim(@PathVariable Long id, @RequestBody Claim claim) {
        Optional<Claim> updated = service.updateClaim(id, claim);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated.get());
    }
}
