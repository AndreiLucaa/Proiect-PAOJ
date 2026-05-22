package fooddelivery.model;

public enum PaymentStatus {
    PENDING("In asteptare"),
    COMPLETED("Finalizata"),
    REFUNDED("Rambursata");

    private final String displayName;

    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
