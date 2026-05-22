package fooddelivery.model;

import java.util.Objects;

public class Courier extends User {
    private VehicleType vehicleType;
    private boolean available;
    private double rating;

    public Courier() {}

    public Courier(String name, String email, String phone, Address address, VehicleType vehicleType) {
        super(name, email, phone, address);
        this.vehicleType = vehicleType;
        this.available = true;
        this.rating = 0.0;
    }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    @Override
    public String getDisplayInfo() {
        return String.format("[Curier #%d] %s | %s | Vehicul: %s | Disponibil: %s | Rating: %.1f",
                id, name, phone, vehicleType.getDisplayName(), available ? "Da" : "Nu", rating);
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Courier c = (Courier) o;
        return id == c.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
