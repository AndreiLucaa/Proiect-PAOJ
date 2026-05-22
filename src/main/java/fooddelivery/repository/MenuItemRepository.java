package fooddelivery.repository;

import fooddelivery.model.MenuItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuItemRepository {
    private final Connection connection;

    public MenuItemRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public MenuItem save(MenuItem item) {
        String sql = "INSERT INTO menu_items (restaurant_id, name, description, price, category, available) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, item.getRestaurantId());
            stmt.setString(2, item.getName());
            stmt.setString(3, item.getDescription());
            stmt.setDouble(4, item.getPrice());
            stmt.setString(5, item.getCategory());
            stmt.setBoolean(6, item.isAvailable());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) { item.setId(keys.getInt(1)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea produsului: " + e.getMessage(), e);
        }
        return item;
    }

    public MenuItem findById(int id) {
        String sql = "SELECT * FROM menu_items WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) { return mapResultSet(rs); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea produsului: " + e.getMessage(), e);
        }
        return null;
    }

    public List<MenuItem> findByRestaurantId(int restaurantId) {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE restaurant_id = ? ORDER BY category, name";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) { items.add(mapResultSet(rs)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea meniului: " + e.getMessage(), e);
        }
        return items;
    }

    public void delete(int id) {
        String sql = "DELETE FROM menu_items WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea produsului: " + e.getMessage(), e);
        }
    }

    private MenuItem mapResultSet(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setRestaurantId(rs.getInt("restaurant_id"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getDouble("price"));
        item.setCategory(rs.getString("category"));
        item.setAvailable(rs.getBoolean("available"));
        return item;
    }
}
