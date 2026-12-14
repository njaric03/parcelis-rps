package rs.parcelis.service;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.parcelis.dto.CaseFileRequest;
import rs.parcelis.dto.CaseFileResponse;
import rs.parcelis.dto.CaseFileSummary;
import rs.parcelis.model.Candidate;
import rs.parcelis.model.CaseFile;
import rs.parcelis.model.CaseStatus;
import rs.parcelis.model.Location;
import rs.parcelis.repository.CaseFileRepository;
import rs.parcelis.repository.LocationRepository;
import rs.parcelis.security.CurrentUser;

/**
 * Tok predmeta: priprema, pregled, odobravanje.
 * Analitičar menja samo svoj predmet i samo dok je u pripremi, a kontrolor odlučuje samo dok je na pregledu.
 */
@Service
public class CaseFileService {
    private final CaseFileRepository caseFileRepository;
    private final LocationRepository locationRepository;

    public CaseFileService(CaseFileRepository caseFileRepository, LocationRepository locationRepository) {
        this.caseFileRepository = caseFileRepository;
        this.locationRepository = locationRepository;
    }

    // --- Čitanje ---

    @Transactional(readOnly = true)
    public List<CaseFileSummary> findAll() {
        return caseFileRepository.findAllByOrderByIdDesc().stream().map(CaseFileSummary::from).toList();
    }

    @Transactional(readOnly = true)
    public CaseFileResponse findById(Long id) {
        return CaseFileResponse.from(getCaseFile(id));
    }

    // --- Radnje analitičara ---

    @Transactional
    public CaseFileResponse create(CaseFileRequest request, CurrentUser user) {
        CaseFile caseFile = new CaseFile(user.username(), user.name());
        copyFields(request, caseFile);
        return save(caseFile);
    }

    @Transactional
    public CaseFileResponse update(Long id, CaseFileRequest request, CurrentUser user) {
        CaseFile caseFile = getEditableCaseFile(id, user);
        if (!Objects.equals(request.version(), caseFile.getVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Predmet je u međuvremenu izmenjen. Osvežite stranu.");
        }
        copyFields(request, caseFile);
        return save(caseFile);
    }

    @Transactional
    public void delete(Long id, CurrentUser user) {
        caseFileRepository.delete(getEditableCaseFile(id, user));
    }

    @Transactional
    public CaseFileResponse addCandidate(Long id, Long locationId, CurrentUser user) {
        CaseFile caseFile = getEditableCaseFile(id, user);
        if (caseFile.hasCandidate(locationId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lokacija je već u predmetu.");
        }
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lokacija ne postoji."));
        caseFile.addCandidate(location);
        return save(caseFile);
    }

    @Transactional
    public CaseFileResponse removeCandidate(Long id, Long locationId, CurrentUser user) {
        CaseFile caseFile = getEditableCaseFile(id, user);
        caseFile.removeCandidate(locationId);
        return save(caseFile);
    }

    @Transactional
    public CaseFileResponse sendToReview(Long id, CurrentUser user) {
        CaseFile caseFile = getEditableCaseFile(id, user);
        if (caseFile.getCandidates().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dodajte bar jednu lokaciju pre slanja.");
        }
        caseFile.getCandidates().forEach(Candidate::copyLocationData);
        caseFile.changeStatus(CaseStatus.IN_REVIEW, user.name(), null);
        return save(caseFile);
    }

    // --- Radnje kontrolora ---

    @Transactional
    public CaseFileResponse approve(Long id, String comment, CurrentUser user) {
        CaseFile caseFile = getCaseFileInReview(id);
        caseFile.changeStatus(CaseStatus.APPROVED, user.name(), comment);
        return save(caseFile);
    }

    @Transactional
    public CaseFileResponse returnForChanges(Long id, String comment, CurrentUser user) {
        CaseFile caseFile = getCaseFileInReview(id);
        caseFile.getCandidates().forEach(Candidate::clearCopiedData);
        caseFile.changeStatus(CaseStatus.IN_PREPARATION, user.name(), comment);
        return save(caseFile);
    }

    // --- Pomoćne metode ---

    private CaseFile getCaseFile(Long id) {
        return caseFileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Predmet ne postoji."));
    }

    private CaseFile getEditableCaseFile(Long id, CurrentUser user) {
        CaseFile caseFile = getCaseFile(id);
        if (!caseFile.getAnalystUsername().equals(user.username())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Predmet vodi drugi analitičar.");
        }
        if (caseFile.getStatus() != CaseStatus.IN_PREPARATION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Predmet može da se menja samo dok je u pripremi.");
        }
        return caseFile;
    }

    private CaseFile getCaseFileInReview(Long id) {
        CaseFile caseFile = getCaseFile(id);
        if (caseFile.getStatus() != CaseStatus.IN_REVIEW) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Predmet nije na pregledu.");
        }
        return caseFile;
    }

    private static void copyFields(CaseFileRequest request, CaseFile caseFile) {
        caseFile.setName(request.name());
        caseFile.setClient(request.client());
        caseFile.setMinArea(request.minArea());
        caseFile.setMaxPrice(request.maxPrice());
        caseFile.setTruckAccessRequired(request.truckAccessRequired());
        caseFile.setNote(request.note());
    }

    /** Flush odmah upisuje izmene, da odgovor nosi novu verziju predmeta. */
    private CaseFileResponse save(CaseFile caseFile) {
        return CaseFileResponse.from(caseFileRepository.saveAndFlush(caseFile));
    }
}
