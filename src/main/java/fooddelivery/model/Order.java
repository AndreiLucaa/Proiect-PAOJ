package fooddelivery.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Order implements Displayable {
    private int id;
    private Customer customer;
    private Restaurant restaurant;
    private Courier courier;
    private List<OrderItem> items;
    private OrderStatus status;
    private double totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;

    public Order() {
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Order(Customer customer, Restaurant restaurant, List<OrderItem> items) {
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = items != null ? items : new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.totalPrice = calculateTotal();
    }

    public double calculateTotal() {
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
    public Courier getCourier() { return courier; }
    public void setCourier(Courier courier) { this.courier = courier; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }

    @Override
    public String getDisplayInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[Comanda #%d] Status: %s | Client: %s | Restaurant: %s | Total: %.2f RON | Data: %s",
                id, status.getDisplayName(),
                customer != null ? customer.getName() : "N/A",
                restaurant != null ? restaurant.getName() : "N/A",
                totalPrice, createdAt));
        if (courier != null) {
            sb.append(" | Curier: ").append(courier.getName());
        }
        return sb.toString();
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return id == order.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
