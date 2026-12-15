package rs.parcelis.dtos;

import rs.parcelis.entities.Location;
import rs.parcelis.entities.TruckAccess;

public record LocationResponse(Long id, String name, Integer area, Integer price, TruckAccess truckAccess,
        double latitude, double longitude, String note) {
    public static LocationResponse from(Location location) {
        return new LocationResponse(
                location.getId(),
                location.getName(),
                location.getArea(),
                location.getPrice(),
                location.getTruckAccess(),
                location.getLatitude(),
                location.getLongitude(),
                location.getNote());
    }
}
