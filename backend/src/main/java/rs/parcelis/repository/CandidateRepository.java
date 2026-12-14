package rs.parcelis.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.parcelis.model.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    boolean existsByLocationId(Long locationId);
}
