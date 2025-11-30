package smarthome.model.devices;

import smarthome.model.SmartDevice;
import smarthome.model.interfaces.Schedulable;
import java.time.LocalTime;

public class Thermostat extends SmartDevice implements Schedulable {
    private double targetTemperature;
    private double currentTemperature;
    private LocalTime scheduledTime;
    private String mode;
    
    public Thermostat(String deviceId) {
        super(deviceId, 2.5);
        this.targetTemperature = 22.0;
        this.currentTemperature = 20.0;
        this.mode = "AUTO";
    }
    
    public void setTargetTemperature(double temp) {
        if (temp < 10 || temp > 35) {
            throw new IllegalArgumentException("Temperature must be between 10°C and 35°C");
        }
        this.targetTemperature = temp;
    }
    
    public double getTargetTemperature() {
        return targetTemperature;
    }
    
    public double getCurrentTemperature() {
        return currentTemperature;
    }
    
    public void setMode(String mode) {
        this.mode = mode;
    }
    
    public String getMode() {
        return mode;
    }
    
    @Override
    public void schedule(LocalTime time) {
        this.scheduledTime = time;
    }
    
    @Override
    public LocalTime getScheduledTime() {
        return scheduledTime;
    }
    
    @Override
    public String getStatus() {
        return String.format("Thermostat %s: %s | Target: %.1f°C | Current: %.1f°C | Mode: %s", 
            deviceId, isOn ? "ON" : "OFF", targetTemperature, currentTemperature, mode);
    }
    
    @Override
    public String getDeviceType() {
        return "Thermostat";
    }
}