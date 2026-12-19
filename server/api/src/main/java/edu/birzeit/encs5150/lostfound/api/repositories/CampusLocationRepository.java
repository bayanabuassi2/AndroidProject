package edu.birzeit.encs5150.lostfound.api.repositories;

import edu.birzeit.encs5150.lostfound.api.models.CampusLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CampusLocationRepository extends JpaRepository<CampusLocation, Long> {

    Optional<CampusLocation> findByNameIgnoreCase(String name);
}
