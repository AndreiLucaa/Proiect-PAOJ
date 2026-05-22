package fooddelivery.model;

import java.util.Objects;

public class MenuItem implements Displayable {
    private int id;
    private int restaurantId;
    private String name;
    private String description;
    private double price;
    private String category;
    private boolean available;

    public MenuItem() {}

    public MenuItem(int restaurantId, String name, String description, double price, String category) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.available = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String getDisplayInfo() {
        return String.format("  [#%d] %-25s | %-15s | %7.2f RON | %s",
                id, name, category, price, available ? "Disponibil" : "Indisponibil");
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuItem m = (MenuItem) o;
        return id == m.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
