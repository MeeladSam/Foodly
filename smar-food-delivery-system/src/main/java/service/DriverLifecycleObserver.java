
package service;

import domain.Driver;
import domain.DriverStatus;
import domain.Order;
import domain.OrderStatus;
import observer.OrderStatusObserver;
import persistence.DriverRepository;
import persistence.InMemoryDatabase;
import persistence.RestaurantRepository;
import domain.Restaurant;

public class DriverLifecycleObserver implements OrderStatusObserver {

    private final InMemoryDatabase database;
    private final DriverRepository driverRepository;
    private final RestaurantRepository restaurantRepository;

    public DriverLifecycleObserver(InMemoryDatabase database) {
        this.database = database;
        this.driverRepository = new DriverRepository(database);
        this.restaurantRepository = new RestaurantRepository(database);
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

            if (driver == null) {
                return;
            }

            Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId());

            if (newStatus == OrderStatus.DELIVERED && restaurant != null) {
                driver.completeTrip(
                        DriverAssignmentService.tripDistance(driver, restaurant, order));
            }

            driver.setStatus(DriverStatus.AVAILABLE);
        }
    }
}
