package smarthome.model.devices;

import smarthome.model.SmartDevice;
import smarthome.model.interfaces.SensorDevice;

public class SmokeDetector extends SmartDevice implements SensorDevice {
    private boolean triggered;
    
    public SmokeDetector(String deviceId) {
        super(deviceId, 0.002);
        this.triggered = false;
        turnOn();
    }
    
    @Override
    public boolean isTriggered() {
        return triggered;
    }
    
    @Override
    public void simulateEvent() {
        this.triggered = true;
    }
    
    @Override
    public void resetSensor() {
        this.triggered = false;
    }
    
    @Override
    public String getStatus() {
        return String.format("SmokeDetector %s: %s | %s", 
            deviceId, isOn ? "ACTIVE" : "INACTIVE", 
            triggered ? "⚠️ SMOKE DETECTED!" : "Normal");
    }
    
    @Override
    public String getDeviceType() {
        return "SmokeDetector";
    }
}
