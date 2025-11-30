package smarthome.model.interfaces;

import java.time.LocalTime;

public interface Schedulable {
    void schedule(LocalTime time);
    LocalTime getScheduledTime();
}
