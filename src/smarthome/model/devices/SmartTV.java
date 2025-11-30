package smarthome.model.devices;

import smarthome.model.SmartDevice;

public class SmartTV extends SmartDevice {
    private int volume;
    private int channel;
    
    public SmartTV(String deviceId) {
        super(deviceId, 0.15);
        this.volume = 30;
        this.channel = 1;
    }
    
    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Volume must be between 0 and 100");
        }
        this.volume = volume;
    }
    
    public int getVolume() {
        return volume;
    }
    
    public void setChannel(int channel) {
        if (channel < 1) {
            throw new IllegalArgumentException("Channel must be at least 1");
        }
        this.channel = channel;
    }
    
    public int getChannel() {
        return channel;
    }
    
    @Override
    public String getStatus() {
        return String.format("SmartTV %s: %s | Volume: %d | Channel: %d", 
            deviceId, isOn ? "ON" : "OFF", volume, channel);
    }
    
    @Override
    public String getDeviceType() {
        return "SmartTV";
    }
}
