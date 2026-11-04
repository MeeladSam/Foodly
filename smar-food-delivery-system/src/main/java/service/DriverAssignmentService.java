package service;

import domain.Driver;
import domain.DriverStatus;
import domain.Order;
import domain.OrderStatus;
import persistence.DriverRepository;
import persistence.InMemoryDatabase;
import persistence.OrderRepository;

public class DriverAssignmentService {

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

            if (order.getStatus() == OrderStatus.CANCELLED
                    || order.getStatus() == OrderStatus.DELIVERED) {

                throw new InvalidOrderException(
                    "Driver cannot be assigned to this order."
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

            driver.setStatus(DriverStatus.BUSY);
            order.setAssignedDriverId(driver.getId());

            return driver;
        }
    }
}