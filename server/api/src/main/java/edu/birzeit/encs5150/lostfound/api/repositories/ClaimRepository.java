package edu.birzeit.encs5150.lostfound.api.repositories;

import edu.birzeit.encs5150.lostfound.api.models.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByClientRef(String clientRef);

    List<Claim> findByReportClientRef(String reportClientRef);

    // true if this student already has an active claim on this report
    boolean existsByReportClientRefAndClaimantEmailAndStatusIn(String reportClientRef,
                                                               String claimantEmail,
                                                               Collection<String> statuses);
}
