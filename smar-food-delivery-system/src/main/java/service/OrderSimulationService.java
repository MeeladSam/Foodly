
package service;

import domain.Order;
import domain.OrderStatus;
import persistence.InMemoryDatabase;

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

    private final long stepDelay;
    private final TimeUnit timeUnit;

    // Normal application: 10 seconds between stages.
    public OrderSimulationService(InMemoryDatabase database) {
        this(database, 10, TimeUnit.SECONDS);
    }

    // Configurable timing for tests.
    public OrderSimulationService(
            InMemoryDatabase database,
            long stepDelay,
            TimeUnit timeUnit) {

        if (database == null || timeUnit == null || stepDelay <= 0) {
            throw new IllegalArgumentException(
                    "Invalid simulation configuration.");
        }

        this.database = database;
        this.driverService = new DriverAssignmentService(database);
        this.stepDelay = stepDelay;
        this.timeUnit = timeUnit;
    }

    // Called after manager confirms and selects SIMULATED.
    public void start(Order order) {

        if (order == null ||
                order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Simulation requires a confirmed order.");
        }

        // CONFIRMED -> PREPARING after 10 seconds.
        scheduleTransition(
                order,
                OrderStatus.CONFIRMED,
                OrderStatus.PREPARING,
                stepDelay
        );

        // PREPARING -> READY after 20 seconds.
        scheduleTransition(
                order,
                OrderStatus.PREPARING,
                OrderStatus.READY,
                2 * stepDelay
        );

        // Start driver assignment after 30 seconds.
        scheduler.schedule(
                () -> attemptDelivery(order),
                3 * stepDelay,
                timeUnit
        );
    }

    // Called when a MANUAL order reaches READY.
    public void startDeliveryAfterReady(Order order) {

        if (order == null ||
                order.getStatus() != OrderStatus.READY) {
            throw new IllegalArgumentException(
                    "Delivery requires a ready order.");
        }

        scheduler.schedule(
                () -> attemptDelivery(order),
                stepDelay,
                timeUnit
        );
    }

    // Used to enforce the same delay in Manual Mode.
    public long getStepDelayNanos() {
        return timeUnit.toNanos(stepDelay);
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
                            DriverAssignmentService.strategyFor(order)
                    );

                } catch (InvalidOrderException e) {

                    if (!"No eligible drivers available."
                            .equals(e.getMessage())) {

                        throw new IllegalStateException(
                                "Driver assignment failed for order #"
                                        + order.getId(), e);
                    }

                    // Retry after 10 seconds if no driver is available.
                    scheduler.schedule(
                            () -> attemptDelivery(order),
                            stepDelay,
                            timeUnit
                    );

                    return;
                }
            }

            // Driver assigned successfully.
            order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

            // Complete delivery automatically.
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
