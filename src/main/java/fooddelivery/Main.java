package fooddelivery;

import fooddelivery.model.*;
import fooddelivery.repository.DatabaseConnection;
import fooddelivery.service.*;
import fooddelivery.exception.*;

import java.util.*;

//clasa principala
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static RestaurantService restaurantService;
    private static CustomerService customerService;
    private static CourierService courierService;
    private static OrderService orderService;
    private static ReviewService reviewService;
    private static PaymentService paymentService;

    public static void main(String[] args) {
        System.out.println("FOOD DELIVERY SYSTEM");

        // Initialize database and services
        DatabaseConnection.getInstance();
        restaurantService = RestaurantService.getInstance();
        customerService = CustomerService.getInstance();
        courierService = CourierService.getInstance();
        orderService = OrderService.getInstance();
        reviewService = ReviewService.getInstance();
        paymentService = PaymentService.getInstance();

        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt("Alegeti optiunea: ");
            System.out.println();

            try {
                switch (option) {
                    case 1 -> addRestaurant();
                    case 2 -> addMenuItem();
                    case 3 -> addCustomer();
                    case 4 -> addCourier();
                    case 5 -> placeOrder();
                    case 6 -> viewOrderStatus();
                    case 7 -> updateOrderStatus();
                    case 8 -> cancelOrder();
                    case 9 -> searchBycuisine();
                    case 10 -> viewMenu();
                    case 11 -> addReview();
                    case 12 -> topRestaurants();
                    case 13 -> courierDeliveries();
                    case 14 -> salesReport();
                    case 15 -> filterOrdersByStatus();
                    case 0 -> running = false;
                    default -> System.out.println("Optiune invalida. Incercati din nou.");
                }
            } catch (EntityNotFoundException | InvalidInputException e) {
                System.out.println("    Eroare: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Eroare neasteptata: " + e.getMessage());
            }

            if (running) {
                System.out.println("\nApasati ENTER pentru a continua...");
                scanner.nextLine();
            }
        }

        DatabaseConnection.getInstance().closeConnection();
        System.out.println("La revedere!");
        System.exit(0);
    }

    private static void printMenu() {
        System.out.println("\n MENIU");
        System.out.println("1. Adauga restaurant");
        System.out.println("2. Adauga produs in meniu");
        System.out.println("3. Adauga client");
        System.out.println("4. Adauga curier");
        System.out.println("5. Plaseaza comanda");
        System.out.println("6. Vizualizare status comanda");
        System.out.println("7. Actualizare status comanda");
        System.out.println("8. Anulare comanda");
        System.out.println("9. Cauta restaurante dupa tip bucatarie");
        System.out.println("10. Vizualizare meniu restaurant");
        System.out.println("11. Adauga recenzie");
        System.out.println("12. Top restaurante dupa rating");
        System.out.println("13. Vizualizare livrari curier");
        System.out.println("14. Raport vanzari restaurant");
        System.out.println("15. Filtrare comenzi dupa status");
        System.out.println("0. Iesire");
    }

    // adaug restaurant
    private static void addRestaurant() {
        System.out.println("--- Adauga Restaurant ---");
        String name = readString("Nume restaurant: ");
        String street = readString("Strada: ");
        String city = readString("Oras: ");
        String zip = readString("Cod postal: ");
        CuisineType cuisine = selectCuisineType();
        Restaurant r = restaurantService.addRestaurant(name, street, city, zip, cuisine);
        System.out.println("Restaurant adaugat: " + r.getDisplayInfo());
    }

    // adaug produs in meniu
    private static void addMenuItem() {
        System.out.println("--- Adauga Produs in Meniu ---");
        listRestaurants();
        int restaurantId = readInt("ID restaurant: ");
        String name = readString("Nume produs: ");
        String description = readString("Descriere: ");
        double price = readDouble("Pret(Lei): ");
        String category = readString("Categorie: ");
        MenuItem item = restaurantService.addMenuItem(restaurantId, name, description, price, category);
        System.out.println("Produs adaugat: " + item.getDisplayInfo());
    }

    // adaug client
    private static void addCustomer() {
        System.out.println("--- Adauga Client ---");
        String name = readString("Nume: ");
        String email = readString("Email: ");
        String phone = readString("Telefon: ");
        String street = readString("Strada: ");
        String city = readString("Oras: ");
        String zip = readString("Cod postal: ");
        Customer c = customerService.addCustomer(name, email, phone, street, city, zip);
        System.out.println("Client adaugat: " + c.getDisplayInfo());
    }

    // adaug curier
    private static void addCourier() {
        System.out.println("--- Adauga Curier ---");
        String name = readString("Nume: ");
        String email = readString("Email: ");
        String phone = readString("Telefon: ");
        String street = readString("Strada: ");
        String city = readString("Oras: ");
        VehicleType vehicle = selectVehicleType();
        Courier c = courierService.addCourier(name, email, phone, street, city, vehicle);
        System.out.println("Curier adaugat: " + c.getDisplayInfo());
    }

    // plaseaza comanda
    private static void placeOrder() {
        System.out.println("--- Plaseaza Comanda ---");

        // clientii disponibili
        TreeSet<Customer> customers = customerService.getAllCustomersSorted();
        if (customers.isEmpty()) {
            System.out.println("Nu exista clienti. Adaugati unul mai intai.");
            return;
        }
        System.out.println("Clienti disponibili:");
        customers.forEach(c -> System.out.println("  " + c.getDisplayInfo()));

        int customerId = readInt("ID client: ");

        // restaurantele disponibile
        listRestaurants();
        int restaurantId = readInt("ID restaurant: ");

        // meniul restaurantului
        List<MenuItem> menu = restaurantService.getMenu(restaurantId);
        if (menu.isEmpty()) {
            System.out.println("Meniul este gol.");
            return;
        }
        System.out.println("\nMeniu:");
        menu.forEach(m -> System.out.println(m.getDisplayInfo()));

        // adaug produsele in comanda
        Map<Integer, Integer> items = new LinkedHashMap<>();
        System.out.println("\nAdaugati produse (ID cantitate). Tastati 0 pentru finalizare.");
        while (true) {
            int itemId = readInt("  ID produs (0 = finalizare): ");
            if (itemId == 0)
                break;
            int qty = readInt("  Cantitate: ");
            items.put(itemId, items.getOrDefault(itemId, 0) + qty);
        }

        if (items.isEmpty()) {
            System.out.println("Comanda anulata - niciun produs selectat.");
            return;
        }

        Customer customer = customerService.getCustomer(customerId);
        int availablePoints = customer.getLoyaltyPoints();
        int pointsToUse = 0;

        if (availablePoints >= 10) {
            System.out.println("\nAi " + availablePoints + " puncte de loialitate (10 puncte = 1 RON reducere).");
            String ans = readString("Vrei sa folosesti puncte pentru reducere? [da/nu]: ");
            if (ans.equalsIgnoreCase("da")) {
                int pts = readInt("Cate puncte vrei sa folosesti? ");
                if (pts > availablePoints) {
                    System.out.println("Ai doar " + availablePoints + " puncte. Se vor folosi toate.");
                    pointsToUse = availablePoints;
                } else if (pts < 0) {
                    pointsToUse = 0;
                } else {
                    pointsToUse = pts;
                }
            }
        }

        // metoda de plata
        PaymentMethod method = selectPaymentMethod();

        Order order = orderService.placeOrder(customerId, restaurantId, items, pointsToUse);
        paymentService.processPayment(order.getId(), method);

        System.out.println("Comanda plasata cu succes!");
        System.out.println(order.getDisplayInfo());
        System.out.println("Produse comandate:");
        order.getItems().forEach(i -> System.out.println(i.toString()));
    }

    // vizualizare status comanda
    private static void viewOrderStatus() {
        int orderId = readInt("ID comanda: ");
        OrderStatus status = orderService.getOrderStatus(orderId);
        Order order = orderService.getOrder(orderId);
        System.out.println(order.getDisplayInfo());
        System.out.println("Status: " + status.getDisplayName());
    }

    // actualizare status comanda
    private static void updateOrderStatus() {
        int orderId = readInt("ID comanda: ");
        Order order = orderService.getOrder(orderId);
        System.out.println("Status curent: " + order.getStatus().getDisplayName());
        System.out.println("Statusuri disponibile:");
        OrderStatus[] statuses = OrderStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, statuses[i].getDisplayName());
        }
        int idx = readInt("Selectati noul status (1-" + statuses.length + "): ");
        if (idx < 1 || idx > statuses.length) {
            System.out.println("Index invalid.");
            return;
        }
        orderService.updateOrderStatus(orderId, statuses[idx - 1]);
        System.out.println("Status actualizat la: " + statuses[idx - 1].getDisplayName());
    }

    // anulare comanda
    private static void cancelOrder() {
        int orderId = readInt("ID comanda de anulat: ");
        orderService.cancelOrder(orderId);
        System.out.println("Comanda #" + orderId + " a fost anulata.");
    }

    // cauta restaurante dupa tip bucatarie
    private static void searchBycuisine() {
        CuisineType cuisine = selectCuisineType();
        List<Restaurant> results = restaurantService.searchByCuisineType(cuisine);
        if (results.isEmpty()) {
            System.out.println("Nu s-au gasit restaurante de tip " + cuisine.getDisplayName());
        } else {
            System.out.println("Restaurante " + cuisine.getDisplayName() + ":");
            results.forEach(r -> System.out.println("  " + r.getDisplayInfo()));
        }
    }

    // vizualizare meniu restaurant
    private static void viewMenu() {
        listRestaurants();
        int restaurantId = readInt("ID restaurant: ");
        Restaurant r = restaurantService.getRestaurant(restaurantId);
        List<MenuItem> menu = restaurantService.getMenu(restaurantId);
        System.out.println("\n=== Meniu: " + r.getName() + " ===");
        if (menu.isEmpty()) {
            System.out.println("  Meniul este gol.");
        } else {
            menu.forEach(m -> System.out.println(m.getDisplayInfo()));
        }
    }

    // adaug recenzie
    private static void addReview() {
        System.out.println("--- Adauga Recenzie ---");
        int customerId = readInt("ID client: ");
        listRestaurants();
        int restaurantId = readInt("ID restaurant: ");
        int rating = readInt("Rating (1-5): ");
        String comment = readString("Comentariu: ");
        Review review = reviewService.addReview(customerId, restaurantId, rating, comment);
        System.out.println("Recenzie adaugata: " + review.getDisplayInfo());
    }

    // top restaurante dupa rating
    private static void topRestaurants() {
        int limit = readInt("Cate restaurante sa afisam? ");
        List<Restaurant> top = restaurantService.getTopRatedRestaurants(limit);
        if (top.isEmpty()) {
            System.out.println("Nu exista restaurante.");
        } else {
            System.out.println("\n=== Top " + limit + " Restaurante ===");
            int rank = 1;
            for (Restaurant r : top) {
                System.out.printf("  %d. %s%n", rank++, r.getDisplayInfo());
            }
        }
    }

    // vizualizare livrari curier
    private static void courierDeliveries() {
        List<Courier> couriers = courierService.getAllCouriers();
        if (couriers.isEmpty()) {
            System.out.println("Nu exista curieri.");
            return;
        }
        System.out.println("Curieri:");
        couriers.forEach(c -> System.out.println("  " + c.getDisplayInfo()));
        int courierId = readInt("ID curier: ");
        List<Order> deliveries = orderService.getCourierDeliveries(courierId);
        if (deliveries.isEmpty()) {
            System.out.println("Curierul nu are livrari.");
        } else {
            System.out.println("\nLivrari curier #" + courierId + ":");
            deliveries.forEach(o -> System.out.println("  " + o.getDisplayInfo()));
        }
    }

    // raport vanzari restaurant
    private static void salesReport() {
        listRestaurants();
        int restaurantId = readInt("ID restaurant: ");
        String report = restaurantService.getSalesReport(restaurantId);
        System.out.println("\n" + report);
    }

    // filtrare comenzi dupa status
    private static void filterOrdersByStatus() {
        System.out.println("Selectati statusul:");
        OrderStatus[] statuses = OrderStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, statuses[i].getDisplayName());
        }
        int idx = readInt("Optiune: ");
        if (idx < 1 || idx > statuses.length) {
            System.out.println("Index invalid.");
            return;
        }
        List<Order> orders = orderService.getOrdersByStatus(statuses[idx - 1]);
        if (orders.isEmpty()) {
            System.out.println("Nu exista comenzi cu status: " + statuses[idx - 1].getDisplayName());
        } else {
            System.out.println("\nComenzi - " + statuses[idx - 1].getDisplayName() + ":");
            orders.forEach(o -> System.out.println("  " + o.getDisplayInfo()));
        }
    }

    // metode ajutatoare
    private static void listRestaurants() {
        TreeMap<Integer, Restaurant> restaurants = restaurantService.getAllRestaurants();
        if (restaurants.isEmpty()) {
            System.out.println("Nu exista restaurante.");
        } else {
            System.out.println("Restaurante disponibile:");
            restaurants.values().forEach(r -> System.out.println("  " + r.getDisplayInfo()));
        }
    }

    private static CuisineType selectCuisineType() {
        CuisineType[] types = CuisineType.values();
        System.out.println("Tipuri bucatarie:");
        for (int i = 0; i < types.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, types[i].getDisplayName());
        }
        int idx = readInt("Selectati tipul: ");
        if (idx < 1 || idx > types.length) {
            System.out.println("Selectie invalida, se foloseste 'Altele'.");
            return CuisineType.OTHER;
        }
        return types[idx - 1];
    }

    private static VehicleType selectVehicleType() {
        VehicleType[] types = VehicleType.values();
        System.out.println("Tip vehicul:");
        for (int i = 0; i < types.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, types[i].getDisplayName());
        }
        int idx = readInt("Selectati tipul: ");
        if (idx < 1 || idx > types.length) {
            System.out.println("Selectie invalida, se foloseste 'Masina'.");
            return VehicleType.CAR;
        }
        return types[idx - 1];
    }

    private static PaymentMethod selectPaymentMethod() {
        PaymentMethod[] methods = PaymentMethod.values();
        System.out.println("Metoda de plata:");
        for (int i = 0; i < methods.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, methods[i].getDisplayName());
        }
        int idx = readInt("Selectati metoda: ");
        if (idx < 1 || idx > methods.length) {
            System.out.println("Selectie invalida, se foloseste 'Numerar'.");
            return PaymentMethod.CASH;
        }
        return methods[idx - 1];
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Introduceti un numar valid.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Introduceti un numar valid.");
            }
        }
    }

}
