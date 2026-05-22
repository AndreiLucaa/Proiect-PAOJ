package fooddelivery.model;

public enum CuisineType {
    ITALIAN("Italieneasca"),
    CHINESE("Chineza"),
    MEXICAN("Mexicana"),
    JAPANESE("Japoneza"),
    ROMANIAN("Romaneasca"),
    INDIAN("Indiana"),
    AMERICAN("Americana"),
    OTHER("Altele");

    private final String displayName;

    CuisineType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
