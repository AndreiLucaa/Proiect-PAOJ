package fooddelivery.service;

import fooddelivery.audit.AuditService;
import fooddelivery.exception.InvalidInputException;
import fooddelivery.model.*;
import fooddelivery.repository.PaymentRepository;

public class PaymentService {
    private static PaymentService instance;
    private final PaymentRepository paymentRepo;
    private final OrderService orderService;
    private final AuditService auditService;

    private PaymentService() {
        this.paymentRepo = new PaymentRepository();
        this.orderService = OrderService.getInstance();
        this.auditService = AuditService.getInstance();
    }

    public static synchronized PaymentService getInstance() {
        if (instance == null) { instance = new PaymentService(); }
        return instance;
    }

    public Payment processPayment(int orderId, PaymentMethod method) {
        Order order = orderService.getOrder(orderId);

        // Check if payment already exists
        Payment existing = paymentRepo.findByOrderId(orderId);
        if (existing != null) throw new InvalidInputException("Plata pentru comanda #" + orderId + " a fost deja procesata.");

        Payment payment = new Payment(orderId, order.getTotalPrice(), method);
        payment.complete();
        paymentRepo.save(payment);

        // Update order to confirmed
        if (order.getStatus() == OrderStatus.PENDING) {
            orderService.updateOrderStatus(orderId, OrderStatus.CONFIRMED);
        }

        auditService.log("PROCESEAZA_PLATA");
        return payment;
    }

    public Payment getPayment(int orderId) {
        return paymentRepo.findByOrderId(orderId);
    }
}
