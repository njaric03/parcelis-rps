package rs.parcelis.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.parcelis.dtos.LocationRequest;
import rs.parcelis.dtos.LocationResponse;
import rs.parcelis.entities.Location;
import rs.parcelis.repos.CandidateRepository;
import rs.parcelis.repos.LocationRepository;

@Service
public class LocationService {
    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Transactional(readOnly = true)
    public List<LocationResponse> getAll() {
        return locationRepository.findAllByOrderByName().stream().map(LocationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public LocationResponse getById(Long id) {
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

    private LocationResponse save(Location location) {
        return LocationResponse.from(locationRepository.save(location));
    }
}
