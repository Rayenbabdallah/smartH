package smarthome.model.devices;

import smarthome.model.SmartDevice;
import smarthome.model.interfaces.SensorDevice;

public class MotionSensor extends SmartDevice implements SensorDevice {
    private boolean triggered;
    
    public MotionSensor(String deviceId) {
        super(deviceId, 0.003);
        this.triggered = false;
    }
    
    @Override
    public boolean isTriggered() {
        return triggered;
    }
    
    @Override
    public void simulateEvent() {
        if (isOn) {
            this.triggered = true;
        }
    }
    
    @Override
    public void resetSensor() {
        this.triggered = false;
    }
    
    @Override
    public String getStatus() {
        return String.format("MotionSensor %s: %s | %s", 
            deviceId, isOn ? "ARMED" : "DISARMED", 
            triggered ? "MOTION DETECTED" : "No Motion");
    }
    
    @Override
    public String getDeviceType() {
        return "MotionSensor";
    }
}
