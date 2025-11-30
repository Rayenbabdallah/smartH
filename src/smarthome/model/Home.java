package smarthome.model;

import smarthome.utils.DeviceNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Home {
    private String homeName;
    private Map<String, Room> rooms;
    
    public Home(String homeName) {
        this.homeName = homeName;
        this.rooms = new HashMap<>();
    }
    
    public void addRoom(Room room) {
        rooms.put(room.getRoomName(), room);
    }
    
    public void removeRoom(String roomName) {
        rooms.remove(roomName);
    }
    
    public Room getRoom(String roomName) {
        return rooms.get(roomName);
    }
    
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }
    
    public SmartDevice findDeviceById(String deviceId) throws DeviceNotFoundException {
        for (Room room : rooms.values()) {
            for (SmartDevice device : room.getDevices()) {
                if (device.getDeviceId().equals(deviceId)) {
                    return device;
                }
            }
        }
        throw new DeviceNotFoundException("Device with ID " + deviceId + " not found");
    }
    
    public List<SmartDevice> findDevicesByType(String deviceType) {
        List<SmartDevice> result = new ArrayList<>();
        for (Room room : rooms.values()) {
            for (SmartDevice device : room.getDevices()) {
                if (device.getDeviceType().equalsIgnoreCase(deviceType)) {
                    result.add(device);
                }
            }
        }
        return result;
    }
    
    public List<SmartDevice> getAllDevices() {
        List<SmartDevice> allDevices = new ArrayList<>();
        for (Room room : rooms.values()) {
            allDevices.addAll(room.getDevices());
        }
        return allDevices;
    }
    
    public double getTotalPowerConsumption() {
        return getAllDevices().stream()
                             .mapToDouble(SmartDevice::getPowerConsumption)
                             .sum();
    }
    
    public double getTotalEnergyUsed() {
        return getAllDevices().stream()
                             .mapToDouble(SmartDevice::getEnergyUsed)
                             .sum();
    }
    
    public String getHomeName() {
        return homeName;
    }
}
