package fooddelivery.service;

import fooddelivery.audit.AuditService;
import fooddelivery.exception.EntityNotFoundException;
import fooddelivery.exception.InvalidInputException;
import fooddelivery.model.*;
import fooddelivery.repository.OrderRepository;
import fooddelivery.repository.MenuItemRepository;

import java.util.*;

public class OrderService {
    private static OrderService instance;
    private final OrderRepository orderRepo;
    private final MenuItemRepository menuItemRepo;
    private final CustomerService customerService;
    private final CourierService courierService;
    private final RestaurantService restaurantService;
    private final AuditService auditService;

    // Map - colectie pentru lookup rapid dupa ID
    private final Map<Integer, Order> orderCache = new HashMap<>();

    private OrderService() {
        this.orderRepo = new OrderRepository();
        this.menuItemRepo = new MenuItemRepository();
        this.customerService = CustomerService.getInstance();
        this.courierService = CourierService.getInstance();
        this.restaurantService = RestaurantService.getInstance();
        this.auditService = AuditService.getInstance();
    }

    public static synchronized OrderService getInstance() {
        if (instance == null) { instance = new OrderService(); }
        return instance;
    }

    /**
     * Plaseaza o comanda noua.
     * @param customerId ID-ul clientului
     * @param restaurantId ID-ul restaurantului
     * @param itemQuantities Map<menuItemId, quantity>
     */
    public Order placeOrder(int customerId, int restaurantId, Map<Integer, Integer> itemQuantities, int pointsToUse) {
        if (itemQuantities == null || itemQuantities.isEmpty()) {
            throw new InvalidInputException("Comanda trebuie sa contina cel putin un produs.");
        }

        Customer customer = customerService.getCustomer(customerId);
        if (pointsToUse > customer.getLoyaltyPoints()) {
            throw new InvalidInputException("Puncte de loialitate insuficiente.");
        }

        Restaurant restaurant = restaurantService.getRestaurant(restaurantId);

        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : itemQuantities.entrySet()) {
            MenuItem menuItem = menuItemRepo.findById(entry.getKey());
            if (menuItem == null) throw new EntityNotFoundException("Produsul cu ID " + entry.getKey() + " nu exista.");
            if (!menuItem.isAvailable()) throw new InvalidInputException("Produsul '" + menuItem.getName() + "' nu este disponibil.");
            if (entry.getValue() <= 0) throw new InvalidInputException("Cantitatea trebuie sa fie pozitiva.");
            items.add(new OrderItem(menuItem, entry.getValue()));
        }

        Order order = new Order(customer, restaurant, items);
        double subtotal = order.calculateTotal();
        double discount = pointsToUse / 10.0;
        double finalTotal = Math.max(0, subtotal - discount);
        order.setTotalPrice(finalTotal);

        if (pointsToUse > 0) {
            customerService.deductLoyaltyPoints(customerId, pointsToUse);
        }

        // Auto-assign available courier
        List<Courier> available = courierService.getAvailableCouriers();
        if (!available.isEmpty()) {
            Courier courier = available.get(0);
            order.setCourier(courier);
            courierService.setAvailability(courier.getId(), false);
        }

        orderRepo.save(order);
        orderCache.put(order.getId(), order);

        // Add loyalty points (1 point per 10 RON) for the remaining amount
        customerService.addLoyaltyPoints(customerId, (int)(finalTotal / 10));

        auditService.log("PLASEAZA_COMANDA");
        return order;
    }

    public OrderStatus getOrderStatus(int orderId) {
        Order order = getOrder(orderId);
        auditService.log("VIZUALIZARE_STATUS_COMANDA");
        return order.getStatus();
    }

    public void updateOrderStatus(int orderId, OrderStatus newStatus) {
        Order order = getOrder(orderId);
        OrderStatus currentStatus = order.getStatus();

        // Validate status transition
        if (currentStatus == OrderStatus.CANCELLED) throw new InvalidInputException("Comanda anulata nu poate fi modificata.");
        if (currentStatus == OrderStatus.DELIVERED) throw new InvalidInputException("Comanda livrata nu poate fi modificata.");

        orderRepo.updateStatus(orderId, newStatus);

        // Free courier when delivered or cancelled
        if ((newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.CANCELLED) && order.getCourier() != null) {
            courierService.setAvailability(order.getCourier().getId(), true);
        }

        orderCache.remove(orderId);
        auditService.log("ACTUALIZARE_STATUS_COMANDA");
    }

    public void cancelOrder(int orderId) {
        updateOrderStatus(orderId, OrderStatus.CANCELLED);
        auditService.log("ANULARE_COMANDA");
    }

    public Order getOrder(int id) {
        Order order = orderRepo.findById(id);
        if (order == null) throw new EntityNotFoundException("Comanda cu ID " + id + " nu a fost gasita.");
        return order;
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        auditService.log("FILTRARE_COMENZI_STATUS");
        return orderRepo.findByStatus(status);
    }

    public List<Order> getCourierDeliveries(int courierId) {
        courierService.getCourier(courierId); // validate exists
        auditService.log("VIZUALIZARE_LIVRARI_CURIER");
        return orderRepo.findByCourierId(courierId);
    }
}
