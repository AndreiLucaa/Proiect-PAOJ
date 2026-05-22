package fooddelivery.model;

public enum PaymentMethod {
    CASH("Numerar"),
    CARD("Card"),
    ONLINE("Online");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
