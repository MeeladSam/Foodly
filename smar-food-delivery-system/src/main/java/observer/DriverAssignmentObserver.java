package observer;

import domain.Order;

public interface DriverAssignmentObserver {

    void onDriverAssigned(Order order, int driverId);
}