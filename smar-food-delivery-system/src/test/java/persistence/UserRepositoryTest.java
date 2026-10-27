package persistence;
import domain.User;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class UserRepositoryTest {

    @Test
    void testFindByEmailNotFound() throws Exception {
        UserRepository repo = new UserRepository();

        assertNull(repo.findByEmail("notfound@example.com"));
    }

    @Test
    void testFindByEmailExists() throws Exception {
        UserRepository repo = new UserRepository();

        User user = repo.findByEmail("test@example.com");

        assertNotNull(user);
        assertEquals("Test User", user.getName());
        assertEquals("Customer", user.getRole());
    }
    
    
}


