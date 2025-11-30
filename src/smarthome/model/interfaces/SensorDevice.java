package smarthome.model.interfaces;

public interface SensorDevice {
    boolean isTriggered();
    void simulateEvent();
    void resetSensor();
}
