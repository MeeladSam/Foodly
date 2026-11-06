package service;

import java.time.LocalDateTime;

public class SystemTimeService implements TimeService {

    @Override
    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}
