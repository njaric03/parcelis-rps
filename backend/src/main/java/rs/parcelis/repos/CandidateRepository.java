package rs.parcelis.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.parcelis.entities.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    boolean existsByLocationId(Long locationId);
}
