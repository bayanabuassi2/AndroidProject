package edu.birzeit.encs5150.lostfound.api.repositories;

import edu.birzeit.encs5150.lostfound.api.models.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findByClientRef(String clientRef);

    List<Report> findByTypeOrderByCreatedAtDesc(String type);

    List<Report> findAllByOrderByCreatedAtDesc();
}
