package rs.parcelis.service;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.parcelis.dto.LocationRequest;
import rs.parcelis.dto.LocationResponse;
import rs.parcelis.model.Location;
import rs.parcelis.repository.CandidateRepository;
import rs.parcelis.repository.LocationRepository;

@Service
public class LocationService {
    private final LocationRepository locationRepository;
    private final CandidateRepository candidateRepository;

    public LocationService(LocationRepository locationRepository, CandidateRepository candidateRepository) {
        this.locationRepository = locationRepository;
        this.candidateRepository = candidateRepository;
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> findAll() {
        return locationRepository.findAllByOrderByName().stream().map(LocationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public LocationResponse findById(Long id) {
        return LocationResponse.from(getLocation(id));
    }

    @Transactional
    public LocationResponse create(LocationRequest request) {
        Location location = new Location();
        copyFields(request, location);
        return save(location);
    }

    @Transactional
    public LocationResponse update(Long id, LocationRequest request) {
        Location location = getLocation(id);
        if (!Objects.equals(request.version(), location.getVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Lokacija je u međuvremenu izmenjena. Osvežite stranu.");
        }
        copyFields(request, location);
        return save(location);
    }

    @Transactional
    public void delete(Long id) {
        Location location = getLocation(id);
        if (candidateRepository.existsByLocationId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Lokacija je u nekom predmetu, pa ne može da se obriše.");
        }
        locationRepository.delete(location);
    }

    // --- Pomoćne metode ---

    private Location getLocation(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lokacija ne postoji."));
    }

    private static void copyFields(LocationRequest request, Location location) {
        location.setName(request.name());
        location.setArea(request.area());
        location.setPrice(request.price());
        location.setTruckAccess(request.truckAccess());
        location.setLatitude(request.latitude());
        location.setLongitude(request.longitude());
        location.setNote(request.note());
    }

    /** Flush odmah upisuje izmene, da odgovor nosi novu verziju lokacije. */
    private LocationResponse save(Location location) {
        return LocationResponse.from(locationRepository.saveAndFlush(location));
    }
}
