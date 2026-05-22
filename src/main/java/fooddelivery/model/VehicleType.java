package fooddelivery.model;

public enum VehicleType {
    BICYCLE("Bicicleta"),
    MOTORCYCLE("Motocicleta"),
    CAR("Masina");

    private final String displayName;

    VehicleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
