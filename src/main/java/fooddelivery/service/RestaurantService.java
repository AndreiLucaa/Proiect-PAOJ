package fooddelivery.service;

import fooddelivery.audit.AuditService;
import fooddelivery.exception.EntityNotFoundException;
import fooddelivery.exception.InvalidInputException;
import fooddelivery.model.*;
import fooddelivery.repository.MenuItemRepository;
import fooddelivery.repository.RestaurantRepository;
import fooddelivery.repository.ReviewRepository;
import fooddelivery.repository.OrderRepository;

import java.util.*;
import java.util.stream.Collectors;

public class RestaurantService {
    private static RestaurantService instance;
    private final RestaurantRepository restaurantRepo;
    private final MenuItemRepository menuItemRepo;
    private final ReviewRepository reviewRepo;
    private final OrderRepository orderRepo;
    private final AuditService auditService;

    // TreeMap - colectie sortata dupa ID
    private final TreeMap<Integer, Restaurant> restaurantCache = new TreeMap<>();

    private RestaurantService() {
        this.restaurantRepo = new RestaurantRepository();
        this.menuItemRepo = new MenuItemRepository();
        this.reviewRepo = new ReviewRepository();
        this.orderRepo = new OrderRepository();
        this.auditService = AuditService.getInstance();
    }

    public static synchronized RestaurantService getInstance() {
        if (instance == null) { instance = new RestaurantService(); }
        return instance;
    }

    public Restaurant addRestaurant(String name, String street, String city, String zipCode, CuisineType cuisineType) {
        if (name == null || name.trim().isEmpty()) throw new InvalidInputException("Numele restaurantului nu poate fi gol.");
        if (street == null || street.trim().isEmpty()) throw new InvalidInputException("Strada nu poate fi goala.");
        if (city == null || city.trim().isEmpty()) throw new InvalidInputException("Orasul nu poate fi gol.");

        Address address = new Address(street.trim(), city.trim(), zipCode, "");
        Restaurant restaurant = new Restaurant(name.trim(), address, cuisineType);
        restaurantRepo.save(restaurant);
        restaurantCache.put(restaurant.getId(), restaurant);
        auditService.log("ADAUGA_RESTAURANT");
        return restaurant;
    }

    public MenuItem addMenuItem(int restaurantId, String name, String description, double price, String category) {
        Restaurant r = getRestaurant(restaurantId);
        if (name == null || name.trim().isEmpty()) throw new InvalidInputException("Numele produsului nu poate fi gol.");
        if (price <= 0) throw new InvalidInputException("Pretul trebuie sa fie pozitiv.");

        MenuItem item = new MenuItem(restaurantId, name.trim(), description, price, category);
        menuItemRepo.save(item);
        auditService.log("ADAUGA_PRODUS_MENIU");
        return item;
    }

    public Restaurant getRestaurant(int id) {
        Restaurant r = restaurantRepo.findById(id);
        if (r == null) throw new EntityNotFoundException("Restaurantul cu ID " + id + " nu a fost gasit.");
        return r;
    }

    public TreeMap<Integer, Restaurant> getAllRestaurants() {
        restaurantCache.clear();
        List<Restaurant> all = restaurantRepo.findAll();
        for (Restaurant r : all) { restaurantCache.put(r.getId(), r); }
        return restaurantCache;
    }

    public List<MenuItem> getMenu(int restaurantId) {
        getRestaurant(restaurantId); // validate exists
        List<MenuItem> menu = menuItemRepo.findByRestaurantId(restaurantId);
        auditService.log("VIZUALIZARE_MENIU");
        return menu;
    }

    public List<Restaurant> searchByCuisineType(CuisineType cuisineType) {
        auditService.log("CAUTA_RESTAURANTE_TIP_BUCATARIE");
        return restaurantRepo.findByCuisineType(cuisineType);
    }

    public List<Restaurant> getTopRatedRestaurants(int limit) {
        List<Restaurant> all = restaurantRepo.findAll();
        auditService.log("TOP_RESTAURANTE_RATING");
        return all.stream()
                .sorted(Comparator.comparingDouble(Restaurant::getRating).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public String getSalesReport(int restaurantId) {
        Restaurant r = getRestaurant(restaurantId);
        List<Order> orders = orderRepo.findByRestaurantId(restaurantId);
        long totalOrders = orders.size();
        long deliveredOrders = orders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED).count();
        double totalRevenue = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(Order::getTotalPrice).sum();

        auditService.log("RAPORT_VANZARI");
        StringBuilder sb = new StringBuilder();
        sb.append("=== Raport Vanzari: ").append(r.getName()).append(" ===\n");
        sb.append("Total comenzi: ").append(totalOrders).append("\n");
        sb.append("Comenzi livrate: ").append(deliveredOrders).append("\n");
        sb.append(String.format("Venituri totale: %.2f RON\n", totalRevenue));
        sb.append(String.format("Rating mediu: %.1f / 5.0\n", r.getRating()));
        return sb.toString();
    }
}
