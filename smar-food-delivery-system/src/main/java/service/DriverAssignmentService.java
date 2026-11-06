package service;

import domain.Driver;
import domain.DriverStatus;
import domain.DriverType;
import domain.Order;
import domain.OrderStatus;
import persistence.DriverRepository;
import persistence.InMemoryDatabase;
import persistence.OrderRepository;
import domain.Restaurant;
import persistence.RestaurantRepository;
import strategy.DriverSelectionStrategy;
import strategy.FastestDriverStrategy;
import strategy.NearestDriverStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class DriverAssignmentService {

	private final RestaurantRepository restaurantRepository;
    private final InMemoryDatabase database;
    private final DriverRepository driverRepository;
    private final OrderRepository orderRepository;

    public DriverAssignmentService() {
        this(InMemoryDatabase.getShared());
    }

    public DriverAssignmentService(InMemoryDatabase database) {
        this.database = database;
        this.driverRepository = new DriverRepository(database);
        this.orderRepository = new OrderRepository(database);
        this.restaurantRepository = new RestaurantRepository(database);
        }

    public Driver assignDriver(int orderId, int driverId)
            throws InvalidOrderException {

        synchronized (database) {

            Order order = orderRepository.findById(orderId);

            if (order == null) {
                throw new InvalidOrderException(
                    "Order not found."
                );
            }

            if (order.getStatus() != OrderStatus.CONFIRMED
                    && order.getStatus() != OrderStatus.PREPARING
                    && order.getStatus() != OrderStatus.READY) {

                throw new InvalidOrderException(
                    "Driver can only be assigned to a confirmed, preparing, or ready order."
                );
            }

            if (order.getAssignedDriverId() != null) {
                throw new InvalidOrderException(
                    "Order already has an assigned driver."
                );
            }

            Driver driver = driverRepository.findById(driverId);

            if (driver == null) {
                throw new InvalidOrderException(
                    "Driver not found."
                );
            }

            if (driver.getStatus() != DriverStatus.AVAILABLE) {
                throw new InvalidOrderException(
                    "Driver is not available."
                );
            }

            Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId());

            if (restaurant == null) {
                throw new InvalidOrderException("Restaurant not found.");
            }

            double trip = tripDistance(driver, restaurant, order);

            if (!driver.canDeliver(order, trip)) {
                throw new InvalidOrderException(String.format(Locale.US,
                        "%s drivers can deliver %s (this trip is %.1f km, %d items).",
                        typeName(driver.getType()), driver.getDeliveryLimit(),
                        trip, order.getItemCount()));
            }

            driver.setStatus(DriverStatus.BUSY);
            order.setAssignedDriverId(driver.getId());

            return driver;
        }
    }
    
    public Driver assignBestDriver(
            int orderId,
            DriverSelectionStrategy strategy)
            throws InvalidOrderException {

        if (strategy == null) {
            throw new IllegalArgumentException(
                "Selection strategy is required."
            );
        }

        synchronized (database) {

            Order order = orderRepository.findById(orderId);

            if (order == null) {
                throw new InvalidOrderException(
                    "Order not found."
                );
            }

            if (order.getStatus() != OrderStatus.CONFIRMED
                    && order.getStatus() != OrderStatus.PREPARING
                    && order.getStatus() != OrderStatus.READY) {

                throw new InvalidOrderException(
                    "Driver can only be assigned to a confirmed, preparing, or ready order."
                );
            }

            if (order.getAssignedDriverId() != null) {
                throw new InvalidOrderException(
                    "Order already has an assigned driver."
                );
            }

            Restaurant restaurant =
                restaurantRepository.findById(
                    order.getRestaurantId()
                );

            if (restaurant == null) {
                throw new InvalidOrderException(
                    "Restaurant not found."
                );
            }

            List<Driver> eligible = new ArrayList<>();

            for (Driver driver : driverRepository.findAvailableDrivers()) {
                if (driver.canDeliver(order, tripDistance(driver, restaurant, order))) {
                    eligible.add(driver);
                }
            }

            Driver selected = strategy.selectDriver(eligible, restaurant);

            if (selected == null) {
                throw new InvalidOrderException(
                    "No eligible drivers available."
                );
            }

            return assignDriver(orderId, selected.getId());
        }
    }

    public Driver getDriver(int driverId) {
        return driverRepository.findById(driverId);
    }

    public static double tripDistance(Driver driver, Restaurant restaurant, Order order) {
        return restaurant.distanceTo(driver.getLocationX(), driver.getLocationY())
                + restaurant.distanceTo(order.getDeliveryX(), order.getDeliveryY());
    }

    public static String typeName(DriverType type) {
        String name = type.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    public static DriverSelectionStrategy strategyFor(Order order) {
        return order.isExpress() ? new FastestDriverStrategy() : new NearestDriverStrategy();
    }
}
