package edu.birzeit.encs5150.lostfound.api.services;

import edu.birzeit.encs5150.lostfound.api.models.CampusLocation;
import edu.birzeit.encs5150.lostfound.api.repositories.CampusLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CampusLocationService {

    @Autowired
    CampusLocationRepository locationRepository;

    public List<CampusLocation> getAll() {
        return locationRepository.findAll();
    }

    /** Adds a location. If the name already exists, the existing one is returned (no duplicates). */
    public CampusLocation addLocation(CampusLocation location) {
        if (location.getName() == null || location.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Location name is required");
        }
        String name = location.getName().trim();
        Optional<CampusLocation> existing = locationRepository.findByNameIgnoreCase(name);
        if (existing.isPresent()) {
            return existing.get();
        }
        location.setId(null);
        location.setName(name);
        if (location.getActive() == null) {
            location.setActive(true);
        }
        return locationRepository.save(location);
    }

    public Optional<CampusLocation> updateLocation(Long id, CampusLocation changes) {
        Optional<CampusLocation> found = locationRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        CampusLocation location = found.get();
        if (changes.getName() != null && !changes.getName().trim().isEmpty()) {
            Optional<CampusLocation> sameName = locationRepository.findByNameIgnoreCase(changes.getName().trim());
            if (sameName.isPresent() && !sameName.get().getId().equals(id)) {
                throw new IllegalStateException("Another location already has this name");
            }
            location.setName(changes.getName().trim());
        }
        if (changes.getAreaDescription() != null) {
            location.setAreaDescription(changes.getAreaDescription());
        }
        if (changes.getActive() != null) {
            location.setActive(changes.getActive());
        }
        return Optional.of(locationRepository.save(location));
    }
}
