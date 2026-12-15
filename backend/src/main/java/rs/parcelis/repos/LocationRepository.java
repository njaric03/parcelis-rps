package rs.parcelis.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.parcelis.entities.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findAllByOrderByName();
}
