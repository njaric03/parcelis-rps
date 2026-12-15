package rs.parcelis.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Kandidat: lokacija koja se razmatra u predmetu.
 *
 * <p>Dok je predmet u pripremi, površina, cena i pristup se čitaju iz lokacije. Pri slanju na pregled se
 * prepisuju ovde, pa kasnija izmena lokacije ne menja ono što kontrolor gleda i odobrava.
 */
@Entity
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private CaseFile caseFile;

    @ManyToOne(fetch = FetchType.LAZY)
    private Location location;

    private Integer copiedArea;
    private Integer copiedPrice;

    @Enumerated(EnumType.STRING)
    private TruckAccess copiedTruckAccess;

    protected Candidate() {
        // traži ga JPA
    }

    public Candidate(CaseFile caseFile, Location location) {
        this.caseFile = caseFile;
        this.location = location;
    }

    public void copyLocationData() {
        copiedArea = location.getArea();
        copiedPrice = location.getPrice();
        copiedTruckAccess = location.getTruckAccess();
    }

    public void clearCopiedData() {
        copiedArea = null;
        copiedPrice = null;
        copiedTruckAccess = null;
    }

    /** Lokacija uvek ima podatak o pristupu (makar UNKNOWN), pa on pokazuje da li je prepisivanje urađeno. */
    private boolean isCopied() {
        return copiedTruckAccess != null;
    }

    public Integer getArea() {
        return isCopied() ? copiedArea : location.getArea();
    }

    public Integer getPrice() {
        return isCopied() ? copiedPrice : location.getPrice();
    }

    public TruckAccess getTruckAccess() {
        return isCopied() ? copiedTruckAccess : location.getTruckAccess();
    }

    public Location getLocation() {
        return location;
    }
}
