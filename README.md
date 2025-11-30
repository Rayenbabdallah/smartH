# 🏠 Smart Home Automation Simulator

**A comprehensive Java-based Smart Home System with JavaFX GUI**

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![License](https://img.shields.io/badge/License-MIT-green)

## 📋 Table of Contents
- [Project Overview](#project-overview)
- [Features](#features)
- [System Requirements](#system-requirements)
- [Installation & Setup](#installation--setup)
- [How to Compile and Run](#how-to-compile-and-run)
- [User Guide](#user-guide)
- [Home Modes Explained](#home-modes-explained)
- [Automation Rules](#automation-rules)
- [Project Structure](#project-structure)
- [OOP Concepts Demonstrated](#oop-concepts-demonstrated)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Project Overview

The Smart Home Automation Simulator is a complete object-oriented Java application that simulates an intelligent home automation system. It features 9 different types of smart devices across 6 rooms, 3 operational modes (HOME, AWAY, NIGHT), automated rule-based responses, and real-time energy monitoring with an interactive JavaFX GUI.

### Key Highlights:
- **22 Java Classes** organized in 5 packages
- **9 Device Types** with unique behaviors
- **3 Home Modes** with automatic device adjustments
- **3 Automation Rules** with sensor triggers
- **Real-time Energy Dashboard** with charts
- **Interactive GUI** with device controls

---

## ✨ Features

### Core Features
✅ **Abstract Class & Inheritance**: `SmartDevice` base class with 9 device implementations  
✅ **4 Interfaces**: Controllable, EnergyConsumer, Schedulable, SensorDevice  
✅ **Multi-Room Structure**: 6 pre-configured rooms (Living Room, Bedroom, Kitchen, Hallway, Front Door, Garage)  
✅ **Device Management**: Add, remove, search devices by ID or type  
✅ **Exception Handling**: Custom `DeviceNotFoundException`  
✅ **Collections Framework**: HashMap for rooms, ArrayList for devices  

### Smart Devices (9 Types)
1. **Light** - Adjustable brightness (0-100%)
2. **Thermostat** - Temperature control (10-35°C), schedulable
3. **SmartTV** - Volume and channel control
4. **SmartSpeaker** - Volume control
5. **Camera** - Motion detection and recording
6. **DoorLock** - Lock/unlock functionality
7. **GarageDoor** - Open/close operation
8. **MotionSensor** - Detects movement, triggers automation
9. **SmokeDetector** - Fire safety, emergency protocols

### Home Modes
The system supports 3 operational modes that automatically configure all devices:

#### 🏡 HOME Mode
- All lights ON at 100% brightness
- Doors UNLOCKED for easy access
- Thermostat at comfortable 22°C
- Motion sensors DISARMED
- **Use when**: Family is home and active

#### 🚗 AWAY Mode
- All lights OFF (energy saving)
- All doors LOCKED (security)
- Motion sensors ARMED
- Cameras ACTIVE and recording
- Thermostat at eco 18°C
- Entertainment devices OFF
- **Use when**: Nobody is home

#### 🌙 NIGHT Mode
- Lights DIMMED to 20% (nighttime navigation)
- Thermostat at sleep-friendly 19°C
- Motion sensors ARMED (security)
- Doors LOCKED
- Entertainment devices OFF
- **Use when**: Sleeping hours

### Automation Rules (IF-THEN Logic)

#### Rule 1: Hallway Night Light
- **Condition**: Motion detected in hallway AND mode is NIGHT
- **Action**: Turn on hallway light at 30% brightness
- **Auto-reset**: Sensor resets after 5 seconds

#### Rule 2: Smoke Emergency Protocol
- **Condition**: Smoke detected in kitchen
- **Actions**: 
  - Unlock ALL doors (emergency exit)
  - Turn off ALL thermostats (stop HVAC)
  - Open garage door (emergency access)
- **Priority**: CRITICAL - overrides all modes

#### Rule 3: Away Mode Security Alert
- **Condition**: Motion detected in living room AND mode is AWAY
- **Actions**:
  - Log security alert
  - Turn on ALL cameras
  - Turn on ALL lights (deter intruders)

### Energy Monitoring
- **Real-time Power Usage**: Current kW consumption
- **Energy Tracking**: Cumulative kWh per device
- **Room Breakdown**: Bar chart showing energy by room
- **Device Type Analysis**: Energy consumption by device category
- **Reset Function**: Clear all energy counters

---

## 💻 System Requirements

- **Java JDK**: Version 11 or higher (21 recommended)
- **JavaFX SDK**: Version 11+ (21 recommended)
- **Operating System**: Windows, macOS, or Linux
- **RAM**: 512 MB minimum
- **Disk Space**: 50 MB

---

## 🔧 Installation & Setup

### Step 1: Download JavaFX SDK
1. Visit [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/)
2. Download JavaFX SDK 21 (or your Java version)
3. Extract to a location (e.g., `D:\java-sdk\javafx-sdk-21.0.9`)

### Step 2: Create Project Structure
```
smartHOME/
├── src/
│   └── smarthome/
│       ├── SmartHomeApp.java
│       ├── model/
│       │   ├── SmartDevice.java
│       │   ├── Room.java
│       │   ├── Home.java
│       │   ├── interfaces/
│       │   │   ├── Controllable.java
│       │   │   ├── EnergyConsumer.java
│       │   │   ├── Schedulable.java
│       │   │   └── SensorDevice.java
│       │   └── devices/
│       │       ├── Light.java
│       │       ├── Thermostat.java
│       │       ├── SmartTV.java
│       │       ├── SmartSpeaker.java
│       │       ├── Camera.java
│       │       ├── DoorLock.java
│       │       ├── GarageDoor.java
│       │       ├── MotionSensor.java
│       │       └── SmokeDetector.java
│       ├── controller/
│       │   ├── CentralController.java
│       │   ├── AutomationRule.java
│       │   └── HomeMode.java
│       ├── ui/
│       │   └── SmartHomeUI.java
│       └── utils/
│           └── DeviceNotFoundException.java
└── out/
```

### Step 3: Copy All Java Files
Copy all 22 Java files to their respective packages as shown above.

---

## 🚀 How to Compile and Run

### Compilation (Windows PowerShell)
```powershell
# Set JavaFX path (modify based on your installation)
$JAVAFX_PATH = "D:\java-sdk\javafx-sdk-21.0.9\lib"

# Compile all files
javac --module-path $JAVAFX_PATH `
      --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base `
      -d out `
      (Get-ChildItem -Path src -Recurse -Include *.java)
```

### Compilation (Linux/Mac Terminal)
```bash
# Set JavaFX path
JAVAFX_PATH="/path/to/javafx-sdk-21/lib"

# Compile
javac --module-path $JAVAFX_PATH \
      --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base \
      -d out \
      $(find src -name "*.java")
```

### Running the Application (Windows)
```powershell
java --module-path "D:\java-sdk\javafx-sdk-21.0.9\lib" `
     --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base `
     -cp out `
     smarthome.SmartHomeApp
```

### Running the Application (Linux/Mac)
```bash
java --module-path /path/to/javafx-sdk-21/lib \
     --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base \
     -cp out \
     smarthome.SmartHomeApp
```

### Using IntelliJ IDEA
1. **Create New Project**: File → New → Project → Java
2. **Add JavaFX Library**: 
   - File → Project Structure → Libraries
   - Click '+' → Java → Select JavaFX lib folder
3. **Configure VM Options** (Run → Edit Configurations):
   ```
   --module-path "D:\java-sdk\javafx-sdk-21.0.9\lib"
   --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base
   ```
4. **Copy all source files** to `src/` folder
5. **Run** `SmartHomeApp.java`

---

## 📖 User Guide

### Main Interface Components

#### 1️⃣ Top Bar (Control Center)
- **Mode Selector**: Dropdown to switch between HOME/AWAY/NIGHT
- **Power Display**: Real-time power consumption in kW
- **Energy Display**: Total cumulative energy in kWh

#### 2️⃣ Left Panel (Device Tree)
- Hierarchical view: Home → Rooms → Devices
- **Double-click** any device to open control panel
- **Refresh button** to update the tree

#### 3️⃣ Center Tabs

**Tab 1: Device Control**
- Shows detailed controls for selected device
- Device-specific controls:
  - **Lights**: ON/OFF + Brightness slider (0-100%)
  - **Thermostat**: ON/OFF + Temperature slider (10-35°C)
  - **SmartTV**: Volume slider + Channel spinner
  - **SmartSpeaker**: Volume slider
  - **DoorLock**: Lock/Unlock button
  - **GarageDoor**: Open/Close button
  - **Sensors**: Simulate Event + Reset buttons
- Real-time power and energy display

**Tab 2: Energy Dashboard**
- **Bar Chart**: Energy consumption by room
- **Device Breakdown**: Table showing energy by device type
- **Reset Button**: Clear all energy counters
- **Auto-updates** every 5 seconds

**Tab 3: Automation Rules**
- List of active automation rules
- Test buttons:
  - **Trigger Hallway Motion**: Test night light automation
  - **Trigger Smoke Detector**: Test emergency protocol
  - **Trigger Living Room Motion**: Test away mode security
  - **Reset All Sensors**: Clear all sensor triggers

#### 4️⃣ Right Panel (Event Log)
- Real-time event logging with timestamps
- Shows all system activities:
  - Device state changes
  - Mode changes
  - Automation rule triggers
  - Errors and alerts
- **Clear Log** button
- Auto-scrolls to latest events

### How to Test Home Modes

#### Testing HOME Mode:
1. Select **HOME** from mode dropdown
2. **Observe** in Event Log:
   - "HOME mode applied: Lights on, doors unlocked..."
3. **Check devices**:
   - All lights should be ON at 100%
   - Door locks should be UNLOCKED
   - Thermostat at 22°C

#### Testing AWAY Mode:
1. Select **AWAY** from mode dropdown
2. **Observe**:
   - All lights turn OFF
   - All doors LOCK
   - Motion sensors ARM
   - Cameras turn ON
3. **Test security**: Click "Trigger Living Room Motion"
   - Should see security alert in log
   - All lights turn ON
   - All cameras activate

#### Testing NIGHT Mode:
1. Select **NIGHT** from mode dropdown
2. **Observe**:
   - Lights dim to 20%
   - Thermostat drops to 19°C
   - Doors LOCK
   - Motion sensors ARM
3. **Test automation**: Click "Trigger Hallway Motion"
   - Hallway light should turn on at 30%
   - Check event log for confirmation

### How to Test Automation Rules

#### Test 1: Night Light Automation
```
1. Set mode to NIGHT
2. Go to "Automation Rules" tab
3. Click "Test: Trigger Hallway Motion"
4. Check Event Log - should see "AUTO: Hallway light turned on"
5. Open Device Control for "HW-Light-1"
6. Verify brightness is at 30%
7. Sensor auto-resets after 5 seconds
```

#### Test 2: Smoke Emergency
```
1. Click "Test: Trigger Smoke Detector"
2. Check Event Log for "🚨 EMERGENCY: Smoke detected!"
3. Verify in Device Tree:
   - All door locks show UNLOCKED
   - Garage door shows OPEN
   - All thermostats show OFF
4. Click "Reset All Sensors" to clear
```

#### Test 3: Away Mode Security
```
1. Set mode to AWAY
2. Click "Test: Living Room Motion (AWAY)"
3. Check Event Log for "⚠️ SECURITY ALERT"
4. Verify all lights turn ON
5. Verify all cameras are ACTIVE
```

### Understanding Energy Monitoring

**Energy Calculation Formula:**
```
Energy (kWh) = Power (kW) × Time (hours)
```

**Device Power Ratings:**
- Light: 0.06 kW (60W)
- Thermostat: 2.5 kW (2500W)
- SmartTV: 0.15 kW (150W)
- SmartSpeaker: 0.02 kW (20W)
- Camera: 0.01 kW (10W)
- DoorLock: 0.005 kW (5W)
- GarageDoor: 0.35 kW (350W)
- MotionSensor: 0.003 kW (3W)
- SmokeDetector: 0.002 kW (2W)

**To Monitor Energy:**
1. Go to "Energy Dashboard" tab
2. Watch the bar chart update every 5 seconds
3. Check "Energy by Device Type" for breakdown
4. Top bar shows total power and energy

**To Reset Counters:**
1. Click "Reset Energy Counters" button
2. All device energy usage resets to 0
3. Chart and breakdown update immediately

---

## 🏗️ Project Structure

```
smarthome/
├── SmartHomeApp.java                 # Main entry point
│
├── model/                            # Data model package
│   ├── SmartDevice.java              # Abstract base class
│   ├── Room.java                     # Room container
│   ├── Home.java                     # Home structure
│   │
│   ├── interfaces/                   # Interface definitions
│   │   ├── Controllable.java         # ON/OFF control
│   │   ├── EnergyConsumer.java       # Energy tracking
│   │   ├── Schedulable.java          # Time scheduling
│   │   └── SensorDevice.java         # Sensor operations
│   │
│   └── devices/                      # Device implementations
│       ├── Light.java                # Smart light
│       ├── Thermostat.java           # HVAC control
│       ├── SmartTV.java              # Television
│       ├── SmartSpeaker.java         # Audio device
│       ├── Camera.java               # Security camera
│       ├── DoorLock.java             # Smart lock
│       ├── GarageDoor.java           # Garage control
│       ├── MotionSensor.java         # Motion detection
│       └── SmokeDetector.java        # Fire safety
│
├── controller/                       # Control logic package
│   ├── CentralController.java        # Main system controller
│   ├── AutomationRule.java           # Rule engine
│   └── HomeMode.java                 # Mode enumeration
│
├── ui/                               # User interface package
│   └── SmartHomeUI.java              # JavaFX GUI
│
└── utils/                            # Utilities package
    └── DeviceNotFoundException.java  # Custom exception
```

**Total Files: 22 Java classes**

---

## 🎓 OOP Concepts Demonstrated

### 1. Abstraction
- **SmartDevice** abstract class defines common behavior
- Abstract methods: `getStatus()`, `getDeviceType()`
- Concrete implementations in device classes

### 2. Inheritance
- All 9 device classes extend `SmartDevice`
- Inherit common attributes: deviceId, isOn, powerUsage, etc.
- Share energy tracking functionality

### 3. Polymorphism
- Method overriding: Each device has unique `getStatus()`
- Runtime polymorphism: `List<SmartDevice>` holds different types
- Interface implementation: Multiple interfaces per device

### 4. Encapsulation
- Private fields with public getters/setters
- Protected methods in SmartDevice
- Data hiding and controlled access

### 5. Interfaces
- **Controllable**: turnOn(), turnOff()
- **EnergyConsumer**: getPowerConsumption(), getEnergyUsed()
- **Schedulable**: schedule(), getScheduledTime()
- **SensorDevice**: isTriggered(), simulateEvent(), resetSensor()

### 6. Composition
- Home **contains** Rooms
- Rooms **contain** SmartDevices
- "Has-a" relationships

### 7. Exception Handling
- Custom exception: `DeviceNotFoundException`
- Try-catch blocks throughout
- Graceful error handling

### 8. Collections Framework
- **HashMap**: Stores rooms by name
- **ArrayList**: Stores devices in rooms
- **List**: Device search results

### 9. Functional Programming
- Lambda expressions in automation rules
- BooleanSupplier for conditions
- Runnable for actions
- Stream API for filtering/mapping

### 10. Design Patterns
- **Observer Pattern**: Event logging system
- **Strategy Pattern**: Automation rules
- **Factory-like**: Device initialization
- **Singleton-like**: CentralController

---

## 🐛 Troubleshooting

### Common Issues

#### ❌ "Module javafx.controls not found"
**Solution**: Ensure JavaFX path is correct in compile/run commands
```powershell
# Verify path exists
Test-Path "D:\java-sdk\javafx-sdk-21.0.9\lib"
```

#### ❌ "Error: Could not find or load main class"
**Solution**: Check classpath includes 'out' directory
```powershell
java -cp out smarthome.SmartHomeApp
```

#### ❌ "Package smarthome.model does not exist"
**Solution**: Ensure all files are in correct package folders
```
src/smarthome/model/SmartDevice.java  ✓
src/SmartDevice.java                   ✗ (wrong location)
```

#### ❌ Home modes don't change devices
**Solution**: 
1. Check Event Log for mode change confirmation
2. Verify devices exist in device tree
3. Try manually refreshing device tree
4. Restart application

#### ❌ Dashboard doesn't update
**Solution**: Dashboard updates every 5 seconds automatically
- Turn devices ON/OFF to see immediate power change
- Wait 5 seconds for chart update
- Check if devices are actually consuming energy (ON state)

#### ❌ Automation rules not triggering
**Solution**:
1. Verify correct mode (e.g., NIGHT for hallway motion)
2. Check sensor is ON/ARMED
3. Look in Event Log for error messages
4. Try "Reset All Sensors" then trigger again

### Performance Tips
- **Energy Tracking**: Reset counters periodically to avoid overflow
- **Event Log**: Clears automatically after 100 entries
- **Timers**: Stopped automatically on window close

---

## 📊 Testing Checklist

### Basic Functionality
- [ ] Application launches without errors
- [ ] Device tree displays all rooms and devices
- [ ] Can double-click devices to open controls
- [ ] ON/OFF buttons work for all devices
- [ ] Device-specific controls function (sliders, spinners)
- [ ] Event log shows activities with timestamps

### Mode Testing
- [ ] HOME mode: Lights on, doors unlocked, thermostat 22°C
- [ ] AWAY mode: Lights off, doors locked, sensors armed
- [ ] NIGHT mode: Lights dimmed, thermostat 19°C, sensors armed
- [ ] Mode changes appear in event log

### Automation Testing
- [ ] Hallway motion in NIGHT mode turns on light
- [ ] Smoke detector triggers emergency protocol
- [ ] Motion in AWAY mode triggers security alert
- [ ] Sensors auto-reset after triggering

### Energy Monitoring
- [ ] Power label updates when devices toggle
- [ ] Energy accumulates over time
- [ ] Bar chart shows room breakdown
- [ ] Device type breakdown displays correctly
- [ ] Reset button clears all counters

### Error Handling
- [ ] Invalid brightness values rejected
- [ ] Invalid temperature values rejected
- [ ] Missing devices throw DeviceNotFoundException
- [ ] Errors logged in event log

---

## 👥 Team Information

**Project**: Smart Home Automation Simulator  
**Course**: Object-Oriented Programming  
**Deadline**: Week of December 15th, 2025  
**Team Size**: 5 students  

### Deliverables
✅ Full Java source code (22 files)  
✅ README documentation (this file)  
✅ Project presentation (slides)  
⭕ Demonstration video (optional)  

---

## 📝 License

This project is created for educational purposes as part of an OOP course assignment.

---

## 🎯 Learning Outcomes

After completing this project, you will have demonstrated:

1. ✅ **Advanced OOP Concepts**: Abstraction, inheritance, polymorphism, encapsulation
2. ✅ **Interface Design**: Multiple interfaces with different purposes
3. ✅ **Exception Handling**: Custom exceptions and error recovery
4. ✅ **Collections Mastery**: HashMap, ArrayList, Stream API
5. ✅ **GUI Development**: JavaFX controls, layouts, charts
6. ✅ **Event-Driven Programming**: Timers, listeners, handlers
7. ✅ **Design Patterns**: Observer, Strategy, Composition
8. ✅ **Real-world Modeling**: Complex system simulation
9. ✅ **Documentation**: Clear, comprehensive technical writing
10. ✅ **Testing**: Comprehensive feature validation

---

## 💡 Tips for Presentation

### Demonstration Flow
1. **Introduction** (2 min)
   - Show main interface
   - Explain system overview

2. **Device Control** (3 min)
   - Demonstrate controlling different devices
   - Show device-specific features

3. **Home Modes** (3 min)
   - Switch between modes
   - Show automatic device adjustments
   - Highlight energy savings in AWAY mode

4. **Automation** (3 min)
   - Trigger hallway motion sensor
   - Demonstrate smoke emergency
   - Show security alerts

5. **Energy Monitoring** (2 min)
   - Show real-time power consumption
   - Display energy charts
   - Demonstrate reset functionality

6. **OOP Concepts** (2 min)
   - Show class diagram
   - Explain inheritance hierarchy
   - Highlight design patterns

### Key Talking Points
- **Scalability**: Easy to add new devices and rooms
- **Real-world Application**: Practical smart home scenarios
- **Error Handling**: Robust exception management
- **Energy Efficiency**: Tracks and optimizes consumption
- **Security**: Automated responses to threats
- **User Experience**: Intuitive GUI design

---

## 📞 Support

For issues or questions:
1. Check the Troubleshooting section
2. Review the User Guide
3. Examine Event Log for error messages
4. Contact your team members or instructor

---

**Happy Coding! 🎉**

*Last Updated: December 2025*
