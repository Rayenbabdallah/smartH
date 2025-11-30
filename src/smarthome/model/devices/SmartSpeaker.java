package smarthome.model.devices;

import smarthome.model.SmartDevice;

public class SmartSpeaker extends SmartDevice {
    private int volume;
    private String currentSong;
    
    public SmartSpeaker(String deviceId) {
        super(deviceId, 0.02);
        this.volume = 50;
        this.currentSong = "None";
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
    
    public void playSong(String song) {
        this.currentSong = song;
        if (!isOn) {
            turnOn();
        }
    }
    
    public String getCurrentSong() {
        return currentSong;
    }
    
    @Override
    public String getStatus() {
        return String.format("SmartSpeaker %s: %s | Volume: %d | Playing: %s", 
            deviceId, isOn ? "ON" : "OFF", volume, currentSong);
    }
    
    @Override
    public String getDeviceType() {
        return "SmartSpeaker";
    }
}
