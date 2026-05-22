package fooddelivery.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Restaurant implements Displayable {
    private int id;
    private String name;
    private Address address;
    private CuisineType cuisineType;
    private double rating;
    private List<MenuItem> menu;

    public Restaurant() {
        this.menu = new ArrayList<>();
    }

    public Restaurant(String name, Address address, CuisineType cuisineType) {
        this.name = name;
        this.address = address;
        this.cuisineType = cuisineType;
        this.rating = 0.0;
        this.menu = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public CuisineType getCuisineType() { return cuisineType; }
    public void setCuisineType(CuisineType cuisineType) { this.cuisineType = cuisineType; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public List<MenuItem> getMenu() { return menu; }
    public void setMenu(List<MenuItem> menu) { this.menu = menu; }

    public void addMenuItem(MenuItem item) {
        this.menu.add(item);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("[Restaurant #%d] %s | %s | %s | Rating: %.1f",
                id, name, cuisineType.getDisplayName(),
                address != null ? address.getDisplayInfo() : "N/A", rating);
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Restaurant r = (Restaurant) o;
        return id == r.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
