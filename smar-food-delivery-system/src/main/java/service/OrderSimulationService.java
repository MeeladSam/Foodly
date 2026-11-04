
package service;

import domain.Order;
import domain.OrderStatus;
import persistence.InMemoryDatabase;
import strategy.NearestDriverStrategy;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class OrderSimulationService {

    private static final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(2, r -> {
                Thread thread = new Thread(r, "OrderSimulation");
                thread.setDaemon(true);
                return thread;
            });

    private final InMemoryDatabase database;
    private final DriverAssignmentService driverService;

    private final long confirmationDelay;
    private final long stepDelay;
    private final TimeUnit timeUnit;

    // Normal application: 30 seconds, then 10 seconds per step
    public OrderSimulationService(InMemoryDatabase database) {
        this(database, 30, 10, TimeUnit.SECONDS);
    }

    // Configurable timing for tests
    public OrderSimulationService(
            InMemoryDatabase database,
            long confirmationDelay,
            long stepDelay,
            TimeUnit timeUnit) {

        if (database == null || timeUnit == null
                || confirmationDelay <= 0 || stepDelay <= 0) {
            throw new IllegalArgumentException(
                    "Invalid simulation configuration.");
        }

        this.database = database;
        this.driverService = new DriverAssignmentService(database);
        this.confirmationDelay = confirmationDelay;
        this.stepDelay = stepDelay;
        this.timeUnit = timeUnit;
    }

    public void start(Order order) {
        scheduleTransition(
                order,
                OrderStatus.PENDING,
                OrderStatus.CONFIRMED,
                confirmationDelay
        );

        scheduleTransition(
                order,
                OrderStatus.CONFIRMED,
                OrderStatus.PREPARING,
                confirmationDelay + stepDelay
        );

        scheduleTransition(
                order,
                OrderStatus.PREPARING,
                OrderStatus.READY,
                confirmationDelay + 2 * stepDelay
        );

        scheduler.schedule(
                () -> attemptDelivery(order),
                confirmationDelay + 3 * stepDelay,
                timeUnit
        );
    }

    private void scheduleTransition(
            Order order,
            OrderStatus expected,
            OrderStatus next,
            long delay) {

        scheduler.schedule(() -> {
            synchronized (database) {
                if (order.getStatus() == expected) {
                    order.setStatus(next);
                }
            }
        }, delay, timeUnit);
    }

    private void attemptDelivery(Order order) {
        synchronized (database) {

            if (order.getStatus() != OrderStatus.READY) {
                return;
            }

            if (order.getAssignedDriverId() == null) {
                try {
                    driverService.assignBestDriver(
                            order.getId(),
                            new NearestDriverStrategy()
                    );

                } catch (InvalidOrderException e) {

                    if (!"No eligible drivers available."
                            .equals(e.getMessage())) {
                        throw new IllegalStateException(
                                "Driver assignment failed for order #"
                                        + order.getId(),
                                e
                        );
                    }

                    scheduler.schedule(
                            () -> attemptDelivery(order),
                            stepDelay,
                            timeUnit
                    );
                    return;
                }
            }

            order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

            scheduler.schedule(() -> {
                synchronized (database) {
                    if (order.getStatus()
                            == OrderStatus.OUT_FOR_DELIVERY) {
                        order.setStatus(OrderStatus.DELIVERED);
                    }
                }
            }, stepDelay, timeUnit);
        }
    }
}
