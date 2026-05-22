package fooddelivery.model;

public enum OrderStatus {
    PENDING("In asteptare"),
    CONFIRMED("Confirmata"),
    PREPARING("In preparare"),
    IN_DELIVERY("In livrare"),
    DELIVERED("Livrata"),
    CANCELLED("Anulata");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
