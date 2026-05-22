package fooddelivery.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Payment implements Displayable {
    private int id;
    private int orderId;
    private double amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private LocalDateTime createdAt;

    public Payment() {}

    public Payment(int orderId, double amount, PaymentMethod method) {
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void complete() { this.status = PaymentStatus.COMPLETED; }
    public void refund() { this.status = PaymentStatus.REFUNDED; }

    @Override
    public String getDisplayInfo() {
        return String.format("[Plata #%d] Comanda #%d | %.2f RON | %s | Status: %s | %s",
                id, orderId, amount, method.getDisplayName(), status.getDisplayName(), createdAt);
    }

    @Override
    public String toString() { return getDisplayInfo(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment p = (Payment) o;
        return id == p.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
