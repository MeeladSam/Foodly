
package service;

import domain.Driver;
import domain.DriverStatus;
import domain.Order;
import domain.OrderStatus;
import observer.OrderStatusObserver;
import persistence.DriverRepository;
import persistence.InMemoryDatabase;

public class DriverLifecycleObserver implements OrderStatusObserver {

    private final InMemoryDatabase database;
    private final DriverRepository driverRepository;

    public DriverLifecycleObserver(InMemoryDatabase database) {
        this.database = database;
        this.driverRepository = new DriverRepository(database);
    }

    @Override
    public void onStatusChanged(
            Order order,
            OrderStatus oldStatus,
            OrderStatus newStatus) {

        if (newStatus != OrderStatus.DELIVERED
                && newStatus != OrderStatus.CANCELLED) {
            return;
        }

        synchronized (database) {
            Integer driverId = order.getAssignedDriverId();

            if (driverId == null) {
                return;
            }

            Driver driver = driverRepository.findById(driverId);

            if (driver != null) {
                driver.setStatus(DriverStatus.AVAILABLE);
            }
        }
    }
}
