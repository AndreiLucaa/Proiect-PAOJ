package fooddelivery.repository;

import fooddelivery.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantRepository {
    private final Connection connection;
    private final AddressRepository addressRepository;

    public RestaurantRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.addressRepository = new AddressRepository();
    }

    public Restaurant save(Restaurant restaurant) {
        if (restaurant.getAddress() != null && restaurant.getAddress().getId() == 0) {
            addressRepository.save(restaurant.getAddress());
        }
        String sql = "INSERT INTO restaurants (name, address_id, cuisine_type, rating) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, restaurant.getName());
            stmt.setInt(2, restaurant.getAddress() != null ? restaurant.getAddress().getId() : 0);
            stmt.setString(3, restaurant.getCuisineType().name());
            stmt.setDouble(4, restaurant.getRating());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                restaurant.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea restaurantului: " + e.getMessage(), e);
        }
        return restaurant;
    }

    public Restaurant findById(int id) {
        String sql = "SELECT * FROM restaurants WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea restaurantului: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Restaurant> findAll() {
        List<Restaurant> restaurants = new ArrayList<>();
        String sql = "SELECT * FROM restaurants ORDER BY name";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                restaurants.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea restaurantelor: " + e.getMessage(), e);
        }
        return restaurants;
    }

    public List<Restaurant> findByCuisineType(CuisineType cuisineType) {
        List<Restaurant> restaurants = new ArrayList<>();
        String sql = "SELECT * FROM restaurants WHERE cuisine_type = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, cuisineType.name());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                restaurants.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la filtrarea restaurantelor: " + e.getMessage(), e);
        }
        return restaurants;
    }

    public void updateRating(int restaurantId, double rating) {
        String sql = "UPDATE restaurants SET rating = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, rating);
            stmt.setInt(2, restaurantId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea ratingului: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM restaurants WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea restaurantului: " + e.getMessage(), e);
        }
    }

    private Restaurant mapResultSet(ResultSet rs) throws SQLException {
        Restaurant r = new Restaurant();
        r.setId(rs.getInt("id"));
        r.setName(rs.getString("name"));
        r.setCuisineType(CuisineType.valueOf(rs.getString("cuisine_type")));
        r.setRating(rs.getDouble("rating"));
        int addressId = rs.getInt("address_id");
        if (addressId > 0) {
            r.setAddress(addressRepository.findById(addressId));
        }
        return r;
    }
}
