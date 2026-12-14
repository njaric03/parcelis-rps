package rs.parcelis.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;

/**
 * Predmet: zahtev jednog klijenta, lokacije koje se razmatraju i promene stanja.
 * Ne zove se Case jer je case rezervisana reč u Javi.
 */
@Entity
public class CaseFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String client;

    // Uslovi klijenta. Null znači da uslov nije zadat.
    private Integer minArea;
    private Integer maxPrice;
    private boolean truckAccessRequired;

    private String note;

    @Enumerated(EnumType.STRING)
    private CaseStatus status = CaseStatus.IN_PREPARATION;

    // Analitičar koji je otvorio predmet; samo on sme da ga menja.
    private String analystUsername;
    private String analystName;

    @OneToMany(mappedBy = "caseFile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Candidate> candidates = new ArrayList<>();

    @OneToMany(mappedBy = "caseFile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<StatusChange> statusChanges = new ArrayList<>();

    /** Hibernate je povećava pri svakoj izmeni, pa se vidi da li je neko u međuvremenu promenio red. */
    @Version
    private int version;

    protected CaseFile() {
        // traži ga JPA
    }

    public CaseFile(String analystUsername, String analystName) {
        this.analystUsername = analystUsername;
        this.analystName = analystName;
    }

    public boolean hasCandidate(Long locationId) {
        return candidates.stream().anyMatch(candidate -> candidate.getLocation().getId().equals(locationId));
    }

    public void addCandidate(Location location) {
        candidates.add(new Candidate(this, location));
    }

    public void removeCandidate(Long locationId) {
        candidates.removeIf(candidate -> candidate.getLocation().getId().equals(locationId));
    }

    /** Menja stanje i beleži ko je to uradio. */
    public void changeStatus(CaseStatus newStatus, String changedBy, String comment) {
        status = newStatus;
        statusChanges.add(new StatusChange(this, newStatus, changedBy, comment));
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public Integer getMinArea() {
        return minArea;
    }

    public void setMinArea(Integer minArea) {
        this.minArea = minArea;
    }

    public Integer getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Integer maxPrice) {
        this.maxPrice = maxPrice;
    }

    public boolean isTruckAccessRequired() {
        return truckAccessRequired;
    }

    public void setTruckAccessRequired(boolean truckAccessRequired) {
        this.truckAccessRequired = truckAccessRequired;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public CaseStatus getStatus() {
        return status;
    }

    public String getAnalystUsername() {
        return analystUsername;
    }

    public String getAnalystName() {
        return analystName;
    }

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public List<StatusChange> getStatusChanges() {
        return statusChanges;
    }

    public int getVersion() {
        return version;
    }
}
