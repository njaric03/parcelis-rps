package rs.parcelis.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.parcelis.model.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findAllByOrderByName();
}
