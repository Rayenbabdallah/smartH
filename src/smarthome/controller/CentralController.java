package smarthome.controller;

import smarthome.model.*;
import smarthome.model.devices.*;
import smarthome.model.interfaces.SensorDevice;
import smarthome.utils.DeviceNotFoundException;
import java.time.LocalTime;
import java.util.*;


public class CentralController {
    private Home home;
    private HomeMode currentMode;
    private List<AutomationRule> automationRules;
    private List<String> eventLog;
    private Timer schedulerTimer;
    
    public CentralController() {
        this.home = new Home("My Smart Home");
        this.currentMode = HomeMode.HOME;
        this.automationRules = new ArrayList<>();
        this.eventLog = new ArrayList<>();
        initializeHome();
        setupAutomationRules();
        startScheduler();
    }
    
    
    private void initializeHome() {
       
        Room livingRoom = new Room("Living Room");
        livingRoom.addDevice(new Light("LR-Light-1"));
        livingRoom.addDevice(new SmartTV("LR-TV-1"));
        livingRoom.addDevice(new SmartSpeaker("LR-Speaker-1"));
        livingRoom.addDevice(new Thermostat("LR-Thermostat-1"));
        livingRoom.addDevice(new MotionSensor("LR-Motion-1"));
        home.addRoom(livingRoom);
        
     
        Room bedroom = new Room("Bedroom");
        bedroom.addDevice(new Light("BR-Light-1"));
        bedroom.addDevice(new Light("BR-Light-2"));
        bedroom.addDevice(new Thermostat("BR-Thermostat-1"));
        bedroom.addDevice(new SmartSpeaker("BR-Speaker-1"));
        home.addRoom(bedroom);
        
       
        Room kitchen = new Room("Kitchen");
        kitchen.addDevice(new Light("KT-Light-1"));
        kitchen.addDevice(new SmokeDetector("KT-Smoke-1"));
        home.addRoom(kitchen);
        
        
        Room hallway = new Room("Hallway");
        hallway.addDevice(new Light("HW-Light-1"));
        hallway.addDevice(new MotionSensor("HW-Motion-1"));
        home.addRoom(hallway);
        
        
        Room frontDoor = new Room("Front Door");
        frontDoor.addDevice(new DoorLock("FD-Lock-1"));
        frontDoor.addDevice(new Camera("FD-Camera-1"));
        home.addRoom(frontDoor);
        
        
        Room garage = new Room("Garage");
        garage.addDevice(new GarageDoor("GR-Door-1"));
        garage.addDevice(new Light("GR-Light-1"));
        home.addRoom(garage);
        
        logEvent("Home initialized with " + home.getAllDevices().size() + " devices");
    }
    
    /**
     * Setup automation rules with IF-THEN logic
     */
    private void setupAutomationRules() {
        // Rule 1: Motion in hallway during NIGHT mode -> Turn on hallway light (dimmed)
        AutomationRule hallwayMotionRule = new AutomationRule(
            "Hallway Night Light",
            () -> {
                if (currentMode != HomeMode.NIGHT) return false;
                try {
                    MotionSensor sensor = (MotionSensor) home.findDeviceById("HW-Motion-1");
                    return sensor.isTriggered();
                } catch (Exception e) {
                    return false;
                }
            },
            () -> {
                try {
                    Light light = (Light) home.findDeviceById("HW-Light-1");
                    light.turnOn();
                    light.setBrightness(30);
                    logEvent("AUTO: Hallway light turned on (motion detected)");
                    
                    // Auto-reset sensor after action
                    Timer resetTimer = new Timer(true);
                    resetTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            try {
                                MotionSensor sensor = (MotionSensor) home.findDeviceById("HW-Motion-1");
                                sensor.resetSensor();
                            } catch (Exception e) {
                                // Ignore
                            }
                        }
                    }, 5000);
                    
                } catch (Exception e) {
                    logEvent("ERROR: " + e.getMessage());
                }
            }
        );
        automationRules.add(hallwayMotionRule);
        
        // Rule 2: Smoke detected -> EMERGENCY: Unlock all doors and turn off HVAC
        AutomationRule smokeEmergencyRule = new AutomationRule(
            "Smoke Emergency Protocol",
            () -> {
                try {
                    SmokeDetector detector = (SmokeDetector) home.findDeviceById("KT-Smoke-1");
                    return detector.isTriggered();
                } catch (Exception e) {
                    return false;
                }
            },
            () -> {
                try {
                    // Unlock all doors for emergency exit
                    List<SmartDevice> locks = home.findDevicesByType("DoorLock");
                    for (SmartDevice device : locks) {
                        ((DoorLock) device).unlock();
                    }
                    
                    // Turn off all thermostats (HVAC systems)
                    List<SmartDevice> thermostats = home.findDevicesByType("Thermostat");
                    for (SmartDevice device : thermostats) {
                        device.turnOff();
                    }
                    
                    // Open garage door for emergency access
                    List<SmartDevice> garageDoors = home.findDevicesByType("GarageDoor");
                    for (SmartDevice device : garageDoors) {
                        ((GarageDoor) device).open();
                    }
                    
                    logEvent("🚨 EMERGENCY: Smoke detected! All doors unlocked, HVAC off, garage open");
                } catch (Exception e) {
                    logEvent("ERROR: " + e.getMessage());
                }
            }
        );
        automationRules.add(smokeEmergencyRule);
        
        // Rule 3: Living room motion during AWAY mode -> Security Alert
        AutomationRule awayMotionRule = new AutomationRule(
            "Away Mode Security Alert",
            () -> {
                if (currentMode != HomeMode.AWAY) return false;
                try {
                    MotionSensor sensor = (MotionSensor) home.findDeviceById("LR-Motion-1");
                    return sensor.isTriggered();
                } catch (Exception e) {
                    return false;
                }
            },
            () -> {
                logEvent("⚠️ SECURITY ALERT: Motion detected in Living Room while in AWAY mode!");
                
                // Turn on all cameras
                try {
                    List<SmartDevice> cameras = home.findDevicesByType("Camera");
                    for (SmartDevice device : cameras) {
                        device.turnOn();
                        ((Camera) device).detectMotion();
                    }
                    
                    // Turn on all lights to deter intruders
                    List<SmartDevice> lights = home.findDevicesByType("Light");
                    for (SmartDevice device : lights) {
                        device.turnOn();
                    }
                    
                    logEvent("Security response activated: All cameras and lights ON");
                } catch (Exception e) {
                    logEvent("ERROR: " + e.getMessage());
                }
            }
        );
        automationRules.add(awayMotionRule);
        
        logEvent("Automation rules initialized: " + automationRules.size() + " rules active");
    }
    
    /**
     * Start the scheduler that checks automation rules periodically
     */
    private void startScheduler() {
        schedulerTimer = new Timer(true);
        schedulerTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkAutomationRules();
            }
        }, 0, 2000); 
    }
    
    
    private void checkAutomationRules() {
        for (AutomationRule rule : automationRules) {
            rule.execute();
        }
    }
    
   
    public void setMode(HomeMode mode) {
        logEvent("Changing mode from " + currentMode + " to " + mode);
        this.currentMode = mode;
        applyModeSettings();
        logEvent("✓ Home mode changed to: " + mode);
    }
    
    
    private void applyModeSettings() {
        System.out.println("DEBUG: Applying mode settings for " + currentMode);
        
        try {
            switch (currentMode) {
                case HOME:
                    System.out.println("DEBUG: Setting HOME mode...");
                    // HOME MODE: Comfortable living settings
                    // - Lights on at full brightness
                    // - Doors unlocked for easy access
                    // - Thermostat active at comfortable temperature
                    
                    List<SmartDevice> lights = home.findDevicesByType("Light");
                    System.out.println("DEBUG: Found " + lights.size() + " lights");
                    for (SmartDevice device : lights) {
                        device.turnOn();
                        if (device instanceof Light) {
                            ((Light) device).setBrightness(100);
                        }
                        System.out.println("DEBUG: " + device.getDeviceId() + " turned ON, brightness 100%");
                    }
                    
                    List<SmartDevice> locks = home.findDevicesByType("DoorLock");
                    System.out.println("DEBUG: Found " + locks.size() + " locks");
                    for (SmartDevice device : locks) {
                        ((DoorLock) device).unlock();
                        System.out.println("DEBUG: " + device.getDeviceId() + " unlocked");
                    }
                    
                    List<SmartDevice> thermostats = home.findDevicesByType("Thermostat");
                    System.out.println("DEBUG: Found " + thermostats.size() + " thermostats");
                    for (SmartDevice device : thermostats) {
                        device.turnOn();
                        ((Thermostat) device).setTargetTemperature(22.0);
                        ((Thermostat) device).setMode("AUTO");
                        System.out.println("DEBUG: " + device.getDeviceId() + " set to 22°C");
                    }
                    
                    // Turn off motion sensors (not needed when home)
                    List<SmartDevice> sensors = home.findDevicesByType("MotionSensor");
                    for (SmartDevice device : sensors) {
                        device.turnOff();
                        if (device instanceof SensorDevice) {
                            ((SensorDevice) device).resetSensor();
                        }
                    }
                    
                    logEvent("HOME mode applied: Lights on, doors unlocked, climate controlled");
                    break;
                    
                case AWAY:
                    System.out.println("DEBUG: Setting AWAY mode...");
                    // AWAY MODE: Security and energy saving
                    // - All lights off to save energy
                    // - All doors locked for security
                    // - Motion sensors armed
                    // - Cameras active
                    // - Thermostat set to eco mode
                    
                    lights = home.findDevicesByType("Light");
                    System.out.println("DEBUG: Turning off " + lights.size() + " lights");
                    for (SmartDevice device : lights) {
                        device.turnOff();
                        System.out.println("DEBUG: " + device.getDeviceId() + " turned OFF");
                    }
                    
                    locks = home.findDevicesByType("DoorLock");
                    System.out.println("DEBUG: Locking " + locks.size() + " locks");
                    for (SmartDevice device : locks) {
                        ((DoorLock) device).lock();
                        System.out.println("DEBUG: " + device.getDeviceId() + " locked");
                    }
                    
                    sensors = home.findDevicesByType("MotionSensor");
                    System.out.println("DEBUG: Arming " + sensors.size() + " motion sensors");
                    for (SmartDevice device : sensors) {
                        device.turnOn();
                        if (device instanceof SensorDevice) {
                            ((SensorDevice) device).resetSensor();
                        }
                        System.out.println("DEBUG: " + device.getDeviceId() + " armed");
                    }
                    
                    List<SmartDevice> cameras = home.findDevicesByType("Camera");
                    System.out.println("DEBUG: Activating " + cameras.size() + " cameras");
                    for (SmartDevice device : cameras) {
                        device.turnOn();
                        System.out.println("DEBUG: " + device.getDeviceId() + " activated");
                    }
                    
                    thermostats = home.findDevicesByType("Thermostat");
                    for (SmartDevice device : thermostats) {
                        device.turnOn();
                        ((Thermostat) device).setTargetTemperature(18.0); // Eco temperature
                        ((Thermostat) device).setMode("ECO");
                    }
                    
                    
                    List<SmartDevice> tvs = home.findDevicesByType("SmartTV");
                    for (SmartDevice device : tvs) {
                        device.turnOff();
                    }
                    
                    List<SmartDevice> speakers = home.findDevicesByType("SmartSpeaker");
                    for (SmartDevice device : speakers) {
                        device.turnOff();
                    }
                    
                    logEvent("AWAY mode applied: Security armed, energy saving active");
                    break;
                    
                case NIGHT:
                    System.out.println("DEBUG: Setting NIGHT mode...");
                    // NIGHT MODE: Sleep-friendly settings
                    // - Lights dimmed for nighttime navigation
                    // - Thermostat set to sleep temperature
                    // - Motion sensors enabled for security
                    // - Entertainment devices off
                    
                    lights = home.findDevicesByType("Light");
                    System.out.println("DEBUG: Dimming " + lights.size() + " lights to 20%");
                    for (SmartDevice device : lights) {
                        if (device instanceof Light) {
                            Light light = (Light) device;
                            light.turnOn();
                            light.setBrightness(20); // Dim for night
                            System.out.println("DEBUG: " + device.getDeviceId() + " dimmed to 20%");
                        }
                    }
                    
                    thermostats = home.findDevicesByType("Thermostat");
                    System.out.println("DEBUG: Setting " + thermostats.size() + " thermostats to 19°C");
                    for (SmartDevice device : thermostats) {
                        device.turnOn();
                        ((Thermostat) device).setTargetTemperature(19.0); // Cooler for sleep
                        ((Thermostat) device).setMode("NIGHT");
                        System.out.println("DEBUG: " + device.getDeviceId() + " set to 19°C");
                    }
                    
                    sensors = home.findDevicesByType("MotionSensor");
                    System.out.println("DEBUG: Arming " + sensors.size() + " motion sensors");
                    for (SmartDevice device : sensors) {
                        device.turnOn();
                        if (device instanceof SensorDevice) {
                            ((SensorDevice) device).resetSensor();
                        }
                    }
                    
                    
                    tvs = home.findDevicesByType("SmartTV");
                    for (SmartDevice device : tvs) {
                        device.turnOff();
                    }
                    
                    speakers = home.findDevicesByType("SmartSpeaker");
                    for (SmartDevice device : speakers) {
                        device.turnOff();
                    }
                    
                    
                    locks = home.findDevicesByType("DoorLock");
                    for (SmartDevice device : locks) {
                        ((DoorLock) device).lock();
                    }
                    
                    logEvent("NIGHT mode applied: Lights dimmed, temperature lowered, security active");
                    break;
            }
            System.out.println("DEBUG: Mode settings applied successfully");
        } catch (Exception e) {
            System.err.println("ERROR applying mode settings: " + e.getMessage());
            e.printStackTrace();
            logEvent("ERROR applying mode settings: " + e.getMessage());
        }
    }
    
    
    public void logEvent(String event) {
        String timestamp = LocalTime.now().toString();
        if (timestamp.length() > 8) {
            timestamp = timestamp.substring(0, 8);
        }
        eventLog.add("[" + timestamp + "] " + event);
        
        
        if (eventLog.size() > 100) {
            eventLog.remove(0);
        }
    }
    
    
    public void turnOffAllDevices() {
        for (SmartDevice device : home.getAllDevices()) {
            device.turnOff();
        }
        logEvent("All devices turned off");
    }
    
    
    public void turnOnAllDevices() {
        for (SmartDevice device : home.getAllDevices()) {
            device.turnOn();
        }
        logEvent("All devices turned on");
    }
    
    
    public void scheduleDeviceTask(String deviceId, LocalTime time, boolean turnOn) {
        try {
            SmartDevice device = home.findDeviceById(deviceId);
            
            Timer timer = new Timer(true);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    if (turnOn) {
                        device.turnOn();
                        logEvent("SCHEDULED: " + deviceId + " turned ON at " + time);
                    } else {
                        device.turnOff();
                        logEvent("SCHEDULED: " + deviceId + " turned OFF at " + time);
                    }
                }
            }, calculateDelay(time));
            
            logEvent("Task scheduled: " + deviceId + " at " + time);
            
        } catch (DeviceNotFoundException e) {
            logEvent("ERROR: Cannot schedule task - " + e.getMessage());
        }
    }
    
    
    private long calculateDelay(LocalTime targetTime) {
        LocalTime now = LocalTime.now();
        long delay = targetTime.toSecondOfDay() - now.toSecondOfDay();
        if (delay < 0) {
            delay += 86400; 
        }
        return delay * 1000;
    }
    
    
    
    public Home getHome() {
        return home;
    }
    
    public HomeMode getCurrentMode() {
        return currentMode;
    }
    
    public List<String> getEventLog() {
        return new ArrayList<>(eventLog);
    }
    
    public List<AutomationRule> getAutomationRules() {
        return new ArrayList<>(automationRules);
    }
    
    public void addAutomationRule(AutomationRule rule) {
        automationRules.add(rule);
        logEvent("New automation rule added: " + rule.getRuleName());
    }
    
    public void removeAutomationRule(AutomationRule rule) {
        automationRules.remove(rule);
        logEvent("Automation rule removed: " + rule.getRuleName());
    }
    

    public void resetEnergyCounters() {
        for (SmartDevice device : home.getAllDevices()) {
            device.resetEnergyUsed();
        }
        logEvent("All energy counters reset");
    }
    
    
    public String getSystemStatus() {
        int totalDevices = home.getAllDevices().size();
        int devicesOn = (int) home.getAllDevices().stream().filter(SmartDevice::isOn).count();
        double totalPower = home.getTotalPowerConsumption();
        double totalEnergy = home.getTotalEnergyUsed();
        
        return String.format(
            "System Status:\n" +
            "Mode: %s\n" +
            "Devices: %d total, %d ON\n" +
            "Power: %.3f kW\n" +
            "Energy: %.3f kWh\n" +
            "Rules: %d active",
            currentMode, totalDevices, devicesOn, totalPower, totalEnergy, automationRules.size()
        );
    }
    
   
    public void shutdown() {
        if (schedulerTimer != null) {
            schedulerTimer.cancel();
        }
        logEvent("System shutdown");
    }
}