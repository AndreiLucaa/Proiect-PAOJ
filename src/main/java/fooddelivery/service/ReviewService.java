package fooddelivery.service;

import fooddelivery.audit.AuditService;
import fooddelivery.exception.InvalidInputException;
import fooddelivery.model.Review;
import fooddelivery.repository.RestaurantRepository;
import fooddelivery.repository.ReviewRepository;

import java.util.List;

public class ReviewService {
    private static ReviewService instance;
    private final ReviewRepository reviewRepo;
    private final RestaurantRepository restaurantRepo;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    private final AuditService auditService;

    private ReviewService() {
        this.reviewRepo = new ReviewRepository();
        this.restaurantRepo = new RestaurantRepository();
        this.customerService = CustomerService.getInstance();
        this.restaurantService = RestaurantService.getInstance();
        this.auditService = AuditService.getInstance();
    }

    public static synchronized ReviewService getInstance() {
        if (instance == null) { instance = new ReviewService(); }
        return instance;
    }

    public Review addReview(int customerId, int restaurantId, int rating, String comment) {
        if (rating < 1 || rating > 5) throw new InvalidInputException("Rating-ul trebuie sa fie intre 1 si 5.");
        if (comment == null || comment.trim().isEmpty()) throw new InvalidInputException("Comentariul nu poate fi gol.");

        customerService.getCustomer(customerId); // validate
        restaurantService.getRestaurant(restaurantId); // validate

        Review review = new Review(customerId, restaurantId, rating, comment.trim());
        reviewRepo.save(review);

        // Update restaurant average rating
        double avgRating = reviewRepo.getAverageRating(restaurantId);
        restaurantRepo.updateRating(restaurantId, avgRating);

        auditService.log("ADAUGA_RECENZIE");
        return review;
    }

    public List<Review> getRestaurantReviews(int restaurantId) {
        restaurantService.getRestaurant(restaurantId);
        return reviewRepo.findByRestaurantId(restaurantId);
    }
}
