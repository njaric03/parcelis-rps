package rs.parcelis.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.parcelis.entities.CaseFile;

public interface CaseFileRepository extends JpaRepository<CaseFile, Long> {
    List<CaseFile> findAllByOrderByIdDesc();
}
