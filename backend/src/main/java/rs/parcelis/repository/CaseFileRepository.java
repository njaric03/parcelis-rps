package rs.parcelis.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import rs.parcelis.model.CaseFile;

public interface CaseFileRepository extends JpaRepository<CaseFile, Long> {
    /** Kandidati se učitavaju istim upitom, da spisak ne šalje po jedan upit za svaki predmet. */
    @EntityGraph(attributePaths = "candidates")
    List<CaseFile> findAllByOrderByIdDesc();
}
