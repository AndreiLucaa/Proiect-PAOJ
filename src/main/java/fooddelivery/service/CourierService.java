package fooddelivery.service;

import fooddelivery.audit.AuditService;
import fooddelivery.exception.EntityNotFoundException;
import fooddelivery.exception.InvalidInputException;
import fooddelivery.model.*;
import fooddelivery.repository.CourierRepository;

import java.util.List;

public class CourierService {
    private static CourierService instance;
    private final CourierRepository courierRepo;
    private final AuditService auditService;

    private CourierService() {
        this.courierRepo = new CourierRepository();
        this.auditService = AuditService.getInstance();
    }

    public static synchronized CourierService getInstance() {
        if (instance == null) { instance = new CourierService(); }
        return instance;
    }

    public Courier addCourier(String name, String email, String phone, String street, String city, VehicleType vehicleType) {
        if (name == null || name.trim().isEmpty()) throw new InvalidInputException("Numele nu poate fi gol.");
        if (email == null || !email.contains("@")) throw new InvalidInputException("Email invalid.");

        Address address = new Address(street, city, "", "");
        Courier courier = new Courier(name.trim(), email.trim(), phone, address, vehicleType);
        courierRepo.save(courier);
        auditService.log("ADAUGA_CURIER");
        return courier;
    }

    public Courier getCourier(int id) {
        Courier c = courierRepo.findById(id);
        if (c == null) throw new EntityNotFoundException("Curierul cu ID " + id + " nu a fost gasit.");
        return c;
    }

    public List<Courier> getAllCouriers() {
        return courierRepo.findAll();
    }

    public List<Courier> getAvailableCouriers() {
        return courierRepo.findAvailable();
    }

    public void setAvailability(int courierId, boolean available) {
        Courier c = getCourier(courierId);
        c.setAvailable(available);
        courierRepo.update(c);
    }
}
