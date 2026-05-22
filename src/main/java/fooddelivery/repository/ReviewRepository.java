package fooddelivery.repository;

import fooddelivery.model.Review;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewRepository {
    private final Connection connection;

    public ReviewRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Review save(Review review) {
        String sql = "INSERT INTO reviews (customer_id, restaurant_id, rating, comment, created_at) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, review.getCustomerId());
            stmt.setInt(2, review.getRestaurantId());
            stmt.setInt(3, review.getRating());
            stmt.setString(4, review.getComment());
            stmt.setTimestamp(5, Timestamp.valueOf(review.getCreatedAt()));
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) { review.setId(keys.getInt(1)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea recenziei: " + e.getMessage(), e);
        }
        return review;
    }

    public List<Review> findByRestaurantId(int restaurantId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, c.name as customer_name, rest.name as restaurant_name " +
                     "FROM reviews r JOIN customers c ON r.customer_id = c.id " +
                     "JOIN restaurants rest ON r.restaurant_id = rest.id WHERE r.restaurant_id = ? ORDER BY r.created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) { reviews.add(mapResultSet(rs)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea recenziilor: " + e.getMessage(), e);
        }
        return reviews;
    }

    public double getAverageRating(int restaurantId) {
        String sql = "SELECT AVG(rating) as avg_rating FROM reviews WHERE restaurant_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) { return rs.getDouble("avg_rating"); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la calcularea ratingului: " + e.getMessage(), e);
        }
        return 0.0;
    }

    private Review mapResultSet(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setRestaurantId(rs.getInt("restaurant_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) { r.setCreatedAt(ts.toLocalDateTime()); }
        try { r.setCustomerName(rs.getString("customer_name")); } catch (SQLException ignored) {}
        try { r.setRestaurantName(rs.getString("restaurant_name")); } catch (SQLException ignored) {}
        return r;
    }
}
