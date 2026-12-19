package edu.birzeit.encs5150.lostfound.api.controllers;

import edu.birzeit.encs5150.lostfound.api.models.CampusLocation;
import edu.birzeit.encs5150.lostfound.api.services.CampusLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/locations")
public class CampusLocationController {

    @Autowired
    CampusLocationService service;

    // GET /api/locations
    @GetMapping
    public List<CampusLocation> getAllLocations() {
        return service.getAll();
    }

    // POST /api/locations   body: {"name":"Main Library","areaDescription":"...","active":true}
    @PostMapping
    public CampusLocation addLocation(@RequestBody CampusLocation location) {
        return service.addLocation(location);
    }

    // PUT /api/locations/{id}
    @PutMapping("/{id}")
    public ResponseEntity<CampusLocation> updateLocation(@PathVariable Long id, @RequestBody CampusLocation location) {
        Optional<CampusLocation> updated = service.updateLocation(id, location);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated.get());
    }
}
