package smarthome.model.devices;

import smarthome.model.SmartDevice;

public class DoorLock extends SmartDevice {
    private boolean locked;
    
    public DoorLock(String deviceId) {
        super(deviceId, 0.005);
        this.locked = true;
    }
    
    public void lock() {
        this.locked = true;
        turnOn();
    }
    
    public void unlock() {
        this.locked = false;
        turnOn();
    }
    
    public boolean isLocked() {
        return locked;
    }
    
    @Override
    public String getStatus() {
        return String.format("DoorLock %s: %s | %s", 
            deviceId, isOn ? "ACTIVE" : "INACTIVE", 
            locked ? "LOCKED" : "UNLOCKED");
    }
    
    @Override
    public String getDeviceType() {
        return "DoorLock";
    }
}