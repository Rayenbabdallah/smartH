package smarthome.model.devices;

import smarthome.model.SmartDevice;

public class GarageDoor extends SmartDevice {
    private boolean open;
    
    public GarageDoor(String deviceId) {
        super(deviceId, 0.35);
        this.open = false;
    }
    
    public void open() {
        this.open = true;
        turnOn();
    }
    
    public void close() {
        this.open = false;
        turnOn();
    }
    
    public boolean isOpen() {
        return open;
    }
    
    @Override
    public String getStatus() {
        return String.format("GarageDoor %s: %s | %s", 
            deviceId, isOn ? "OPERATING" : "IDLE", 
            open ? "OPEN" : "CLOSED");
    }
    
    @Override
    public String getDeviceType() {
        return "GarageDoor";
    }
}
