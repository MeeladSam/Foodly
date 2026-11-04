package persistence;

import domain.Driver;
import java.util.ArrayList;
import java.util.List;

public class DriverRepository {

    private final InMemoryDatabase database;

    public DriverRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public Driver findById(int id) {
        for (Driver driver : database.getDrivers()) {
            if (driver.getId() == id) {
                return driver;
            }
        }

        return null;
    }

    public List<Driver> findAvailableDrivers() {
        List<Driver> available = new ArrayList<>();

        for (Driver driver : database.getDrivers()) {
            if (driver.isAvailable()) {
                available.add(driver);
            }
        }

        return available;
    }
}