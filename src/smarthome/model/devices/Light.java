package smarthome.model.devices;

import smarthome.model.SmartDevice;

public class Light extends SmartDevice {
    private int brightness;
    
    public Light(String deviceId) {
        super(deviceId, 0.06);
        this.brightness = 100;
    }
    
    @Override
    public void turnOn() {
        super.turnOn();
        if (brightness == 0) {
            brightness = 100;
        }
    }
    
    public void setBrightness(int brightness) {
        if (brightness < 0 || brightness > 100) {
            throw new IllegalArgumentException("Brightness must be between 0 and 100");
        }
        this.brightness = brightness;
        if (brightness == 0 && isOn) {
            turnOff();
        } else if (brightness > 0 && !isOn) {
            turnOn();
        }
    }
    
    public int getBrightness() {
        return brightness;
    }
    
    @Override
    public String getStatus() {
        return String.format("Light %s: %s (Brightness: %d%%)", 
            deviceId, isOn ? "ON" : "OFF", brightness);
    }
    
    @Override
    public String getDeviceType() {
        return "Light";
    }
}
