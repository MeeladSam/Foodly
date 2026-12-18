package service;

import domain.Email;
import domain.User;
import persistence.InMemoryDatabase;
import persistence.UserRepository;

public class AuthService {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AuthService() {

        this(
            new UserRepository(InMemoryDatabase.getShared()),
            NotificationService.forDatabase(
                    InMemoryDatabase.getShared())
        );
    }

    public AuthService(UserRepository userRepository) {
        this(userRepository, new NotificationService());
    }

    public AuthService(
            UserRepository userRepository,
            NotificationService notificationService) {

        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public User login(String email, String password) {

        if (email == null || password == null) {
            return null;
        }

        User user = userRepository.findByEmail(email.trim());

        if (user != null
                && user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }

    public User registerCustomer(
            String name,
            String email,
            String password) {

        if (name == null || name.isBlank()) {

            throw new IllegalArgumentException(
                    "Please enter your full name.");
        }

        Email validatedEmail = Email.forRegistration(email);

        if (password == null || password.length() < 8) {

            throw new IllegalArgumentException(
                    "Password must be at least 8 characters.");
        }

        User user = userRepository.createCustomer(
                name.trim(),
                validatedEmail.value(),
                password);

        notificationService.sendWelcomeEmail(user.getEmail());

        return user;
    }
}