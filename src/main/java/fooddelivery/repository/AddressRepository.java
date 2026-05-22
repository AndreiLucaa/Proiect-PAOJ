package fooddelivery.repository;

import fooddelivery.model.Address;
import java.sql.*;

public class AddressRepository {
    private final Connection connection;

    public AddressRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Address save(Address address) {
        String sql = "INSERT INTO addresses (street, city, zip_code, details) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, address.getStreet());
            stmt.setString(2, address.getCity());
            stmt.setString(3, address.getZipCode());
            stmt.setString(4, address.getDetails());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                address.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea adresei: " + e.getMessage(), e);
        }
        return address;
    }

    public Address findById(int id) {
        String sql = "SELECT * FROM addresses WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Address(rs.getInt("id"), rs.getString("street"),
                        rs.getString("city"), rs.getString("zip_code"), rs.getString("details"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea adresei: " + e.getMessage(), e);
        }
        return null;
    }
}
