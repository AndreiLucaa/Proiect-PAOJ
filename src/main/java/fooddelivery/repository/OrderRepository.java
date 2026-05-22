package fooddelivery.repository;

import fooddelivery.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    private final Connection connection;
    private final CustomerRepository customerRepo;
    private final RestaurantRepository restaurantRepo;
    private final CourierRepository courierRepo;
    private final MenuItemRepository menuItemRepo;

    public OrderRepository() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.customerRepo = new CustomerRepository();
        this.restaurantRepo = new RestaurantRepository();
        this.courierRepo = new CourierRepository();
        this.menuItemRepo = new MenuItemRepository();
    }

    public Order save(Order order) {
        String sql = "INSERT INTO orders (customer_id, restaurant_id, courier_id, status, total_price, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, order.getCustomer().getId());
            stmt.setInt(2, order.getRestaurant().getId());
            if (order.getCourier() != null) { stmt.setInt(3, order.getCourier().getId()); }
            else { stmt.setNull(3, Types.INTEGER); }
            stmt.setString(4, order.getStatus().name());
            stmt.setDouble(5, order.getTotalPrice());
            stmt.setTimestamp(6, Timestamp.valueOf(order.getCreatedAt()));
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) { order.setId(keys.getInt(1)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea comenzii: " + e.getMessage(), e);
        }
        // Save order items
        for (OrderItem item : order.getItems()) {
            item.setOrderId(order.getId());
            saveOrderItem(item);
        }
        return order;
    }

    private void saveOrderItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, item.getOrderId());
            stmt.setInt(2, item.getMenuItem().getId());
            stmt.setInt(3, item.getQuantity());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) { item.setId(keys.getInt(1)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la salvarea elementului comenzii: " + e.getMessage(), e);
        }
    }

    public Order findById(int id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) { return mapResultSet(rs); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea comenzii: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) { orders.add(mapResultSet(rs)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la listarea comenzilor: " + e.getMessage(), e);
        }
        return orders;
    }

    public List<Order> findByStatus(OrderStatus status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) { orders.add(mapResultSet(rs)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la filtrarea comenzilor: " + e.getMessage(), e);
        }
        return orders;
    }

    public List<Order> findByCourierId(int courierId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE courier_id = ? ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, courierId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) { orders.add(mapResultSet(rs)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la cautarea livrarilor: " + e.getMessage(), e);
        }
        return orders;
    }

    public List<Order> findByRestaurantId(int restaurantId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE restaurant_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, restaurantId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) { orders.add(mapResultSet(rs)); }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare: " + e.getMessage(), e);
        }
        return orders;
    }

    public void updateStatus(int orderId, OrderStatus status) {
        String sql = "UPDATE orders SET status = ?, delivered_at = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            if (status == OrderStatus.DELIVERED) { stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now())); }
            else { stmt.setNull(2, Types.TIMESTAMP); }
            stmt.setInt(3, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la actualizarea statusului: " + e.getMessage(), e);
        }
    }

    public void updateCourier(int orderId, int courierId) {
        String sql = "UPDATE orders SET courier_id = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, courierId);
            stmt.setInt(2, orderId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la asignarea curierului: " + e.getMessage(), e);
        }
    }

    private List<OrderItem> findOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                OrderItem oi = new OrderItem();
                oi.setId(rs.getInt("id"));
                oi.setOrderId(rs.getInt("order_id"));
                oi.setQuantity(rs.getInt("quantity"));
                MenuItem mi = menuItemRepo.findById(rs.getInt("menu_item_id"));
                oi.setMenuItem(mi);
                items.add(oi);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la citirea elementelor comenzii: " + e.getMessage(), e);
        }
        return items;
    }

    private Order mapResultSet(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setCustomer(customerRepo.findById(rs.getInt("customer_id")));
        o.setRestaurant(restaurantRepo.findById(rs.getInt("restaurant_id")));
        int courierId = rs.getInt("courier_id");
        if (courierId > 0) { o.setCourier(courierRepo.findById(courierId)); }
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        o.setTotalPrice(rs.getDouble("total_price"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) { o.setCreatedAt(createdAt.toLocalDateTime()); }
        Timestamp deliveredAt = rs.getTimestamp("delivered_at");
        if (deliveredAt != null) { o.setDeliveredAt(deliveredAt.toLocalDateTime()); }
        o.setItems(findOrderItems(o.getId()));
        return o;
    }
}
