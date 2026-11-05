package service;

import java.time.LocalTime;

public class SystemTimeService implements TimeService {

    @Override
    public LocalTime now() {
        return LocalTime.now();
    }
}
