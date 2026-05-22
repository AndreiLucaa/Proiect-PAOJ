package fooddelivery.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Review implements Displayable {
    private int id;
    private int customerId;
    private int restaurantId;
    private String customerName;
    private String restaurantName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    public Review() {}

    public Review(int customerId, int restaurantId, int rating, String comment) {
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String getDisplayInfo() {
        String stars = "★".repeat(rating) + "☆".repeat(5 - rating);
        return String.format("[Review #%d] %s | %s | %s | \"%s\" | %s",
                id, customerName != null ? customerName : "Client #" + customerId,
                restaurantName != null ? restaurantName : "Restaurant #" + restaurantId,
                stars, comment, createdAt);
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Review r = (Review) o;
        return id == r.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
