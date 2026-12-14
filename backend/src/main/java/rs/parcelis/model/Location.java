package rs.parcelis.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

/** Lokacija: zemljište koje može da se ponudi klijentu. Površina i cena su null kad nisu poznate. */
@Entity
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer area;
    private Integer price;

    @Enumerated(EnumType.STRING)
    private TruckAccess truckAccess;

    private double latitude;
    private double longitude;
    private String note;

    /** Hibernate je povećava pri svakoj izmeni, pa se vidi da li je neko u međuvremenu promenio red. */
    @Version
    private int version;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getArea() {
        return area;
    }

    public void setArea(Integer area) {
        this.area = area;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public TruckAccess getTruckAccess() {
        return truckAccess;
    }

    public void setTruckAccess(TruckAccess truckAccess) {
        this.truckAccess = truckAccess;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getVersion() {
        return version;
    }
}
