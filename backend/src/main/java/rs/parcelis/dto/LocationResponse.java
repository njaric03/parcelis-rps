package rs.parcelis.dto;

import rs.parcelis.model.Location;
import rs.parcelis.model.TruckAccess;

public record LocationResponse(Long id, String name, Integer area, Integer price, TruckAccess truckAccess,
        double latitude, double longitude, String note, int version) {
    public static LocationResponse from(Location location) {
        return new LocationResponse(
                location.getId(),
                location.getName(),
                location.getArea(),
                location.getPrice(),
                location.getTruckAccess(),
                location.getLatitude(),
                location.getLongitude(),
                location.getNote(),
                location.getVersion());
    }
}
