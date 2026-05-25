package fooddelivery.service;

import fooddelivery.audit.AuditService;
import fooddelivery.exception.EntityNotFoundException;
import fooddelivery.exception.InvalidInputException;
import fooddelivery.model.*;
import fooddelivery.repository.CustomerRepository;

import java.util.*;

public class CustomerService {
    private static CustomerService instance;
    private final CustomerRepository customerRepo;
    private final AuditService auditService;

    // TreeSet - colectie sortata dupa nume (Comparator)
    private final TreeSet<Customer> customerCache = new TreeSet<>(Comparator.comparing(Customer::getName));

    private CustomerService() {
        this.customerRepo = new CustomerRepository();
        this.auditService = AuditService.getInstance();
    }

    public static synchronized CustomerService getInstance() {
        if (instance == null) { instance = new CustomerService(); }
        return instance;
    }

    public Customer addCustomer(String name, String email, String phone, String street, String city, String zipCode) {
        if (name == null || name.trim().isEmpty()) throw new InvalidInputException("Numele nu poate fi gol.");
        if (email == null || !email.contains("@")) throw new InvalidInputException("Email invalid.");
        if (phone == null || phone.trim().isEmpty()) throw new InvalidInputException("Telefonul nu poate fi gol.");

        Address address = new Address(street, city, zipCode, "");
        Customer customer = new Customer(name.trim(), email.trim(), phone.trim(), address);
        customerRepo.save(customer);
        customerCache.add(customer);
        auditService.log("ADAUGA_CLIENT");
        return customer;
    }

    public Customer getCustomer(int id) {
        Customer c = customerRepo.findById(id);
        if (c == null) throw new EntityNotFoundException("Clientul cu ID " + id + " nu a fost gasit.");
        return c;
    }

    public TreeSet<Customer> getAllCustomersSorted() {
        customerCache.clear();
        customerCache.addAll(customerRepo.findAll());
        return customerCache;
    }

    public void addLoyaltyPoints(int customerId, int points) {
        Customer c = getCustomer(customerId);
        c.addLoyaltyPoints(points);
        customerRepo.update(c);
    }

    public void deductLoyaltyPoints(int customerId, int points) {
        Customer c = getCustomer(customerId);
        c.deductLoyaltyPoints(points);
        customerRepo.update(c);
    }
}
