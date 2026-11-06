package persistence;

import domain.DriverStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DriverRepositoryTest {

    @Test
    void findsDriverById() {
        DriverRepository repository =
            new DriverRepository(new InMemoryDatabase());

        assertEquals("Driver One",
            repository.findById(1).getName());

        assertNull(repository.findById(999));
    }

    @Test
    void returnsOnlyAvailableDrivers() {
        DriverRepository repository =
            new DriverRepository(new InMemoryDatabase());

        assertEquals(15,
            repository.findAvailableDrivers().size());

        assertTrue(repository.findAvailableDrivers()
            .stream()
            .allMatch(driver ->
                driver.getStatus() == DriverStatus.AVAILABLE));
    }
}