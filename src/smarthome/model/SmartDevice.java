package smarthome.model;

import smarthome.model.interfaces.Controllable;
import smarthome.model.interfaces.EnergyConsumer;

public abstract class SmartDevice implements Controllable, EnergyConsumer {
    protected String deviceId;
    protected boolean isOn;
    protected double powerUsage;
    protected double energyUsed;
    protected Room room;
    protected long lastToggleTime;
    
    public SmartDevice(String deviceId, double powerUsage) {
        this.deviceId = deviceId;
        this.powerUsage = powerUsage;
        this.isOn = false;
        this.energyUsed = 0.0;
        this.lastToggleTime = System.currentTimeMillis();
    }
    
    @Override
    public void turnOn() {
        if (!isOn) {
            updateEnergyConsumption();
            isOn = true;
            lastToggleTime = System.currentTimeMillis();
        }
    }
    
    @Override
    public void turnOff() {
        if (isOn) {
            updateEnergyConsumption();
            isOn = false;
            lastToggleTime = System.currentTimeMillis();
        }
    }
    
    protected void updateEnergyConsumption() {
        if (isOn) {
            long currentTime = System.currentTimeMillis();
            double hoursElapsed = (currentTime - lastToggleTime) / (1000.0 * 60 * 60);
            energyUsed += powerUsage * hoursElapsed;
        }
    }
    
    @Override
    public double getPowerConsumption() {
        return isOn ? powerUsage : 0.0;
    }
    
    @Override
    public double getEnergyUsed() {
        updateEnergyConsumption();
        return energyUsed;
    }
    
    public abstract String getStatus();
    public abstract String getDeviceType();
    
    public String getDeviceId() { return deviceId; }
    public boolean isOn() { return isOn; }
    public void setRoom(Room room) { this.room = room; }
    public Room getRoom() { return room; }
    
    public void resetEnergyUsed() {
        updateEnergyConsumption();
        energyUsed = 0.0;
    }
}
