package smarthome.model.devices;

import smarthome.model.SmartDevice;

public class Camera extends SmartDevice {
    private boolean recording;
    private boolean motionDetected;
    
    public Camera(String deviceId) {
        super(deviceId, 0.01);
        this.recording = false;
        this.motionDetected = false;
    }
    
    @Override
    public void turnOn() {
        super.turnOn();
        recording = true;
    }
    
    @Override
    public void turnOff() {
        super.turnOff();
        recording = false;
    }
    
    public boolean isRecording() {
        return recording;
    }
    
    public void detectMotion() {
        this.motionDetected = true;
    }
    
    public void clearMotion() {
        this.motionDetected = false;
    }
    
    public boolean isMotionDetected() {
        return motionDetected;
    }
    
    @Override
    public String getStatus() {
        return String.format("Camera %s: %s | Recording: %s | Motion: %s", 
            deviceId, isOn ? "ON" : "OFF", 
            recording ? "Yes" : "No",
            motionDetected ? "Detected" : "None");
    }
    
    @Override
    public String getDeviceType() {
        return "Camera";
    }
}
