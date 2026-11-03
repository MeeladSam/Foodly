package service;

import domain.User;
import persistence.InMemoryDatabase;
import persistence.UserRepository;
 
/** Handles user authentication and login operations. */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this.userRepository = new UserRepository(InMemoryDatabase.getShared());
    }
    
    public User login(String email, String password) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            return null;
        }

        if (user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }
}