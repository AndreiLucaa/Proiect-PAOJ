package fooddelivery.model;

import java.util.Objects;

public class Customer extends User {
    private int loyaltyPoints;

    public Customer() {
    }

    public Customer(String name, String email, String phone, Address address) {
        super(name, email, phone, address);
        this.loyaltyPoints = 0;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    public void addLoyaltyPoints(int points) {
        this.loyaltyPoints += points;
    }

    public void deductLoyaltyPoints(int points) {
        if (points > this.loyaltyPoints) {
            throw new IllegalArgumentException("Puncte insuficiente.");
        }
        this.loyaltyPoints -= points;
    }

    @Override
    public String getDisplayInfo() {
        return String.format("[Client #%d] %s | %s | %s | Puncte fidelitate: %d",
                id, name, email, phone, loyaltyPoints);
    }

    @Override
    public String toString() {
        return getDisplayInfo();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Customer c = (Customer) o;
        return id == c.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
