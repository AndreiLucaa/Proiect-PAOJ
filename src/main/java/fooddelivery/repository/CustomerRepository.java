package fooddelivery.repository;

import fooddelivery.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepository {
    private final Connection connection;
    private final AddressRepository addressRepository;

    public CustomerRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.addressRepository = new AddressRepository();
    }

    public Customer save(Customer customer) {
        if (customer.getAddress() != null && customer.getAddress().getId() == 0) {
            addressRepository.save(customer.getAddress());
        }
        String sql = "INSERT INTO customers (name, email, phone, address_id, loyalty_points) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getPhone());
            stmt.setInt(4, customer.getAddress() != null ? customer.getAddress().getId() : 0);
            stmt.setInt(5, customer.getLoyaltyPoints());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                customer.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea clientului: " + e.getMessage(), e);
        }
        return customer;
    }

    public Customer findById(int id) {
        String sql = "SELECT * FROM customers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea clientului: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY name";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                customers.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea clientilor: " + e.getMessage(), e);
        }
        return customers;
    }

    public void update(Customer customer) {
        String sql = "UPDATE customers SET name = ?, email = ?, phone = ?, loyalty_points = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getPhone());
            stmt.setInt(4, customer.getLoyaltyPoints());
            stmt.setInt(5, customer.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea clientului: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la stergerea clientului: " + e.getMessage(), e);
        }
    }

    private Customer mapResultSet(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setLoyaltyPoints(rs.getInt("loyalty_points"));
        int addressId = rs.getInt("address_id");
        if (addressId > 0) {
            c.setAddress(addressRepository.findById(addressId));
        }
        return c;
    }
}
