package fooddelivery.repository;

import fooddelivery.model.*;
import java.sql.*;

public class PaymentRepository {
    private final Connection connection;

    public PaymentRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Payment save(Payment payment) {
        String sql = "INSERT INTO payments (order_id, amount, method, status, created_at) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, payment.getOrderId());
            stmt.setDouble(2, payment.getAmount());
            stmt.setString(3, payment.getMethod().name());
            stmt.setString(4, payment.getStatus().name());
            stmt.setTimestamp(5, Timestamp.valueOf(payment.getCreatedAt()));
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) { payment.setId(keys.getInt(1)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea platii: " + e.getMessage(), e);
        }
        return payment;
    }

    public Payment findByOrderId(int orderId) {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) { return mapResultSet(rs); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea platii: " + e.getMessage(), e);
        }
        return null;
    }

    public void updateStatus(int paymentId, PaymentStatus status) {
        String sql = "UPDATE payments SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, paymentId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea platii: " + e.getMessage(), e);
        }
    }

    private Payment mapResultSet(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setOrderId(rs.getInt("order_id"));
        p.setAmount(rs.getDouble("amount"));
        p.setMethod(PaymentMethod.valueOf(rs.getString("method")));
        p.setStatus(PaymentStatus.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) { p.setCreatedAt(ts.toLocalDateTime()); }
        return p;
    }
}
