package fooddelivery.repository;

import fooddelivery.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourierRepository {
    private final Connection connection;
    private final AddressRepository addressRepository;

    public CourierRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.addressRepository = new AddressRepository();
    }

    public Courier save(Courier courier) {
        if (courier.getAddress() != null && courier.getAddress().getId() == 0) {
            addressRepository.save(courier.getAddress());
        }
        String sql = "INSERT INTO couriers (name, email, phone, address_id, vehicle_type, available, rating) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, courier.getName());
            stmt.setString(2, courier.getEmail());
            stmt.setString(3, courier.getPhone());
            stmt.setInt(4, courier.getAddress() != null ? courier.getAddress().getId() : 0);
            stmt.setString(5, courier.getVehicleType().name());
            stmt.setBoolean(6, courier.isAvailable());
            stmt.setDouble(7, courier.getRating());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                courier.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea curierului: " + e.getMessage(), e);
        }
        return courier;
    }

    public Courier findById(int id) {
        String sql = "SELECT * FROM couriers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea curierului: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Courier> findAll() {
        List<Courier> couriers = new ArrayList<>();
        String sql = "SELECT * FROM couriers";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                couriers.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea curierilor: " + e.getMessage(), e);
        }
        return couriers;
    }

    public List<Courier> findAvailable() {
        List<Courier> couriers = new ArrayList<>();
        String sql = "SELECT * FROM couriers WHERE available = TRUE";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                couriers.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea curierilor disponibili: " + e.getMessage(), e);
        }
        return couriers;
    }

    public void update(Courier courier) {
        String sql = "UPDATE couriers SET name = ?, email = ?, phone = ?, vehicle_type = ?, available = ?, rating = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, courier.getName());
            stmt.setString(2, courier.getEmail());
            stmt.setString(3, courier.getPhone());
            stmt.setString(4, courier.getVehicleType().name());
            stmt.setBoolean(5, courier.isAvailable());
            stmt.setDouble(6, courier.getRating());
            stmt.setInt(7, courier.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea curierului: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM couriers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea curierului: " + e.getMessage(), e);
        }
    }

    private Courier mapResultSet(ResultSet rs) throws SQLException {
        Courier c = new Courier();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setVehicleType(VehicleType.valueOf(rs.getString("vehicle_type")));
        c.setAvailable(rs.getBoolean("available"));
        c.setRating(rs.getDouble("rating"));
        int addressId = rs.getInt("address_id");
        if (addressId > 0) {
            c.setAddress(addressRepository.findById(addressId));
        }
        return c;
    }
}
