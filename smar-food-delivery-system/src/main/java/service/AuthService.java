package service;

import domain.User;
import java.sql.SQLException;
import persistence.UserRepository;
 
/** Handles user authentication and login operations. */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this.userRepository = new UserRepository();
    }
    
    public User login(String email, String password) throws SQLException {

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