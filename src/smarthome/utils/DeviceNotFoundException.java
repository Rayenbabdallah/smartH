package smarthome.utils;

public class DeviceNotFoundException extends Exception {
    public DeviceNotFoundException(String message) {
        super(message);
    }
    
    public DeviceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
