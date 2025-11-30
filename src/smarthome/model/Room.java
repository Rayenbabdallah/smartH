package smarthome.model;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private String roomName;
    private List<SmartDevice> devices;
    
    public Room(String roomName) {
        this.roomName = roomName;
        this.devices = new ArrayList<>();
    }
    
    public void addDevice(SmartDevice device) {
        devices.add(device);
        device.setRoom(this);
    }
    
    public void removeDevice(SmartDevice device) {
        devices.remove(device);
        device.setRoom(null);
    }
    
    public List<SmartDevice> getDevices() {
        return new ArrayList<>(devices);
    }
    
    public String getRoomName() {
        return roomName;
    }
    
    public void turnOffAllDevices() {
        for (SmartDevice device : devices) {
            device.turnOff();
        }
    }
    
    public void turnOnAllDevices() {
        for (SmartDevice device : devices) {
            device.turnOn();
        }
    }
    
    public double getTotalPowerConsumption() {
        return devices.stream()
                     .mapToDouble(SmartDevice::getPowerConsumption)
                     .sum();
    }
    
    public double getTotalEnergyUsed() {
        return devices.stream()
                     .mapToDouble(SmartDevice::getEnergyUsed)
                     .sum();
    }
    
    @Override
    public String toString() {
        return roomName + " (" + devices.size() + " devices)";
    }
}
