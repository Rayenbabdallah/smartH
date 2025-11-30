package smarthome.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import smarthome.controller.CentralController;
import smarthome.controller.HomeMode;
import smarthome.model.*;
import smarthome.model.devices.*;
import smarthome.model.interfaces.SensorDevice;
import javafx.scene.chart.*;
import java.util.*;


public class SmartHomeUI {
    private CentralController controller;
    private TreeView<String> deviceTreeView;
    private VBox deviceDetailsPane;
    private TextArea eventLogArea;
    private Label powerLabel;
    private Label energyLabel;
    private BarChart<String, Number> energyChart;
    private TextArea deviceBreakdownArea;
    private Timer uiUpdateTimer;
    private Timer dashboardUpdateTimer;
    private String currentlyDisplayedDeviceLabel; // Track currently displayed device
    
    public SmartHomeUI(CentralController controller) {
        this.controller = controller;
    }
    
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Smart Home Automation Simulator");
        
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        
        // Top: Mode selector and status
        HBox topBar = createTopBar();
        root.setTop(topBar);
        
        // Left: Device tree
        VBox leftPanel = createDeviceTreePanel();
        root.setLeft(leftPanel);
        
        // Center: TabPane with device details and energy dashboard
        TabPane centerTabs = createCenterTabs();
        root.setCenter(centerTabs);
        
        // Right: Event log
        VBox rightPanel = createEventLogPanel();
        root.setRight(rightPanel);
        
        Scene scene = new Scene(root, 1400, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Start UI update timers
        startUIUpdater();
        startDashboardUpdater();
        
        primaryStage.setOnCloseRequest(e -> {
            stopTimers();
            controller.shutdown();
        });
    }
    
    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white;");
        
        Label titleLabel = new Label("🏠 SMART HOME CONTROL CENTER");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        
        Label modeLabel = new Label("Mode:");
        modeLabel.setStyle("-fx-text-fill: white;");
        
        ComboBox<HomeMode> modeSelector = new ComboBox<>();
        modeSelector.getItems().addAll(HomeMode.HOME, HomeMode.AWAY, HomeMode.NIGHT);
        modeSelector.setValue(controller.getCurrentMode());
        modeSelector.setOnAction(e -> {
            HomeMode selectedMode = modeSelector.getValue();
            if (selectedMode != null) {
                System.out.println("UI: Changing mode to " + selectedMode);
                controller.setMode(selectedMode);
                
                // Clear current device display since state has changed
                String previousDevice = currentlyDisplayedDeviceLabel;
                currentlyDisplayedDeviceLabel = null;
                
                // Force immediate UI refresh
                Platform.runLater(() -> {
                    refreshDeviceTree();
                    updateDashboard();
                    updatePowerLabels();
                    
                    // Refresh the device details if one was being displayed
                    if (previousDevice != null) {
                        showDeviceDetails(previousDevice);
                    }
                });
                
                System.out.println("UI: Mode change complete");
            }
        });
        
        powerLabel = new Label("Power: 0.0 kW");
        powerLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");
        
        energyLabel = new Label("Total Energy: 0.0 kWh");
        energyLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        topBar.getChildren().addAll(titleLabel, spacer, modeLabel, modeSelector, 
                                     new Separator(), powerLabel, energyLabel);
        return topBar;
    }
    
    private VBox createDeviceTreePanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(300);
        panel.setStyle("-fx-background-color: #ecf0f1;");
        
        Label label = new Label("Devices by Room");
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        deviceTreeView = new TreeView<>();
        buildDeviceTree();
        deviceTreeView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                TreeItem<String> selected = deviceTreeView.getSelectionModel().getSelectedItem();
                if (selected != null && selected.getParent() != null && 
                    selected.getParent().getParent() != null) {
                    showDeviceDetails(selected.getValue());
                }
            }
        });
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshDeviceTree());
        
        panel.getChildren().addAll(label, deviceTreeView, refreshBtn);
        VBox.setVgrow(deviceTreeView, Priority.ALWAYS);
        return panel;
    }
    
    private void buildDeviceTree() {
        TreeItem<String> root = new TreeItem<>(controller.getHome().getHomeName());
        root.setExpanded(true);
        
        for (Room room : controller.getHome().getAllRooms()) {
            TreeItem<String> roomItem = new TreeItem<>(room.getRoomName());
            roomItem.setExpanded(true);
            
            for (SmartDevice device : room.getDevices()) {
                String deviceLabel = device.getDeviceType() + " - " + device.getDeviceId();
                TreeItem<String> deviceItem = new TreeItem<>(deviceLabel);
                roomItem.getChildren().add(deviceItem);
            }
            
            root.getChildren().add(roomItem);
        }
        
        deviceTreeView.setRoot(root);
    }
    
    private void refreshDeviceTree() {
        buildDeviceTree();
        updatePowerLabels();
    }
    
    private TabPane createCenterTabs() {
        TabPane tabPane = new TabPane();
        
        // Device Details Tab
        Tab detailsTab = new Tab("Device Control");
        detailsTab.setClosable(false);
        deviceDetailsPane = new VBox(10);
        deviceDetailsPane.setPadding(new Insets(15));
        deviceDetailsPane.setAlignment(Pos.TOP_CENTER);
        Label welcomeLabel = new Label("Double-click a device to control it");
        welcomeLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
        deviceDetailsPane.getChildren().add(welcomeLabel);
        ScrollPane detailsScroll = new ScrollPane(deviceDetailsPane);
        detailsScroll.setFitToWidth(true);
        detailsTab.setContent(detailsScroll);
        
        // Energy Dashboard Tab
        Tab energyTab = new Tab("Energy Dashboard");
        energyTab.setClosable(false);
        energyTab.setContent(createEnergyDashboard());
        
        // Automation Rules Tab
        Tab rulesTab = new Tab("Automation Rules");
        rulesTab.setClosable(false);
        rulesTab.setContent(createAutomationPanel());
        
        tabPane.getTabs().addAll(detailsTab, energyTab, rulesTab);
        return tabPane;
    }
    
    private VBox createEnergyDashboard() {
        VBox dashboard = new VBox(15);
        dashboard.setPadding(new Insets(15));
        
        Label title = new Label("Energy Consumption Dashboard");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Bar chart for room-wise energy
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Room");
        yAxis.setLabel("Energy (kWh)");
        
        energyChart = new BarChart<>(xAxis, yAxis);
        energyChart.setTitle("Energy Usage by Room");
        energyChart.setPrefHeight(400);
        energyChart.setLegendVisible(true);
        
        updateEnergyChart();
        
        // Device type breakdown
        Label breakdownLabel = new Label("Energy by Device Type:");
        breakdownLabel.setStyle("-fx-font-weight: bold;");
        
        deviceBreakdownArea = new TextArea();
        deviceBreakdownArea.setEditable(false);
        deviceBreakdownArea.setPrefHeight(150);
        deviceBreakdownArea.setStyle("-fx-font-family: 'Courier New', monospace;");
        updateDeviceBreakdown();
        
        // Reset button
        Button resetBtn = new Button("Reset Energy Counters");
        resetBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        resetBtn.setOnAction(e -> {
            controller.resetEnergyCounters();
            updateDashboard();
        });
        
        dashboard.getChildren().addAll(title, energyChart, breakdownLabel, 
                                       deviceBreakdownArea, resetBtn);
        return dashboard;
    }
    
    private void updateEnergyChart() {
        Platform.runLater(() -> {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Energy Consumed");
            
            for (Room room : controller.getHome().getAllRooms()) {
                double energy = room.getTotalEnergyUsed();
                series.getData().add(new XYChart.Data<>(room.getRoomName(), energy));
            }
            
            energyChart.getData().clear();
            energyChart.getData().add(series);
        });
    }
    
    private void updateDeviceBreakdown() {
        Platform.runLater(() -> {
            Map<String, Double> breakdown = new HashMap<>();
            
            for (SmartDevice device : controller.getHome().getAllDevices()) {
                String type = device.getDeviceType();
                breakdown.put(type, breakdown.getOrDefault(type, 0.0) + device.getEnergyUsed());
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-20s %15s\n", "Device Type", "Energy (kWh)"));
            sb.append("─".repeat(40)).append("\n");
            
            breakdown.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(entry -> {
                    sb.append(String.format("%-20s %15.6f kWh\n", 
                        entry.getKey(), entry.getValue()));
                });
            
            deviceBreakdownArea.setText(sb.toString());
        });
    }
    
    private void updateDashboard() {
        updateEnergyChart();
        updateDeviceBreakdown();
        updatePowerLabels();
    }
    
    private VBox createAutomationPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        
        Label title = new Label("Automation Rules");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        ListView<String> rulesList = new ListView<>();
        updateRulesList(rulesList);
        
        Label testLabel = new Label("Test Automation:");
        testLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Button testMotionBtn = new Button("Test: Trigger Hallway Motion");
        testMotionBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        testMotionBtn.setOnAction(e -> {
            try {
                MotionSensor sensor = (MotionSensor) controller.getHome().findDeviceById("HW-Motion-1");
                sensor.simulateEvent();
                controller.logEvent("Manual: Hallway motion sensor triggered");
            } catch (Exception ex) {
                controller.logEvent("ERROR: " + ex.getMessage());
            }
        });
        
        Button testSmokeBtn = new Button("Test: Trigger Smoke Detector");
        testSmokeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        testSmokeBtn.setOnAction(e -> {
            try {
                SmokeDetector detector = (SmokeDetector) controller.getHome().findDeviceById("KT-Smoke-1");
                detector.simulateEvent();
                controller.logEvent("Manual: Smoke detector triggered");
            } catch (Exception ex) {
                controller.logEvent("ERROR: " + ex.getMessage());
            }
        });
        
        Button testAwayMotionBtn = new Button("Test: Living Room Motion (AWAY)");
        testAwayMotionBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        testAwayMotionBtn.setOnAction(e -> {
            try {
                MotionSensor sensor = (MotionSensor) controller.getHome().findDeviceById("LR-Motion-1");
                sensor.simulateEvent();
                controller.logEvent("Manual: Living room motion sensor triggered");
            } catch (Exception ex) {
                controller.logEvent("ERROR: " + ex.getMessage());
            }
        });
        
        Button resetSensorsBtn = new Button("Reset All Sensors");
        resetSensorsBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        resetSensorsBtn.setOnAction(e -> {
            for (SmartDevice device : controller.getHome().getAllDevices()) {
                if (device instanceof SensorDevice) {
                    ((SensorDevice) device).resetSensor();
                }
            }
            controller.logEvent("All sensors reset");
        });
        
        GridPane buttonGrid = new GridPane();
        buttonGrid.setHgap(10);
        buttonGrid.setVgap(10);
        buttonGrid.add(testMotionBtn, 0, 0);
        buttonGrid.add(testSmokeBtn, 1, 0);
        buttonGrid.add(testAwayMotionBtn, 0, 1);
        buttonGrid.add(resetSensorsBtn, 1, 1);
        
        panel.getChildren().addAll(title, rulesList, testLabel, buttonGrid);
        VBox.setVgrow(rulesList, Priority.ALWAYS);
        return panel;
    }
    
    private void updateRulesList(ListView<String> list) {
        list.getItems().clear();
        for (var rule : controller.getAutomationRules()) {
            list.getItems().add(rule.toString());
        }
    }
    
    private VBox createEventLogPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: #ecf0f1;");
        
        Label label = new Label("Event Log");
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        eventLogArea = new TextArea();
        eventLogArea.setEditable(false);
        eventLogArea.setWrapText(true);
        eventLogArea.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 11px;");
        
        Button clearBtn = new Button("Clear Log");
        clearBtn.setOnAction(e -> eventLogArea.clear());
        
        panel.getChildren().addAll(label, eventLogArea, clearBtn);
        VBox.setVgrow(eventLogArea, Priority.ALWAYS);
        return panel;
    }
    
    private void showDeviceDetails(String deviceLabel) {
        try {
            currentlyDisplayedDeviceLabel = deviceLabel; // Store for auto-refresh
            String deviceId = deviceLabel.split(" - ")[1];
            SmartDevice device = controller.getHome().findDeviceById(deviceId);
            
            deviceDetailsPane.getChildren().clear();
            
            Label titleLabel = new Label(device.getDeviceType() + ": " + device.getDeviceId());
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
            
            Label statusLabel = new Label(device.getStatus());
            statusLabel.setStyle("-fx-font-size: 14px;");
            
            HBox controlBox = new HBox(10);
            controlBox.setAlignment(Pos.CENTER);
            
            Button onBtn = new Button("Turn ON");
            onBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
            onBtn.setOnAction(e -> {
                device.turnOn();
                controller.logEvent(device.getDeviceId() + " turned ON");
                showDeviceDetails(deviceLabel);
                updatePowerLabels();
                updateDashboard();
            });
            
            Button offBtn = new Button("Turn OFF");
            offBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
            offBtn.setOnAction(e -> {
                device.turnOff();
                controller.logEvent(device.getDeviceId() + " turned OFF");
                showDeviceDetails(deviceLabel);
                updatePowerLabels();
                updateDashboard();
            });
            
            controlBox.getChildren().addAll(onBtn, offBtn);
            
            VBox specificControls = new VBox(10);
            specificControls.setAlignment(Pos.CENTER);
            specificControls.setPadding(new Insets(10));
            
            // Device-specific controls
            if (device instanceof Light) {
                Light light = (Light) device;
                Label brightnessLabel = new Label("Brightness: " + light.getBrightness() + "%");
                brightnessLabel.setStyle("-fx-font-weight: bold;");
                Slider brightnessSlider = new Slider(0, 100, light.getBrightness());
                brightnessSlider.setShowTickLabels(true);
                brightnessSlider.setShowTickMarks(true);
                brightnessSlider.setMajorTickUnit(25);
                brightnessSlider.valueProperty().addListener((obs, old, newVal) -> {
                    light.setBrightness(newVal.intValue());
                    brightnessLabel.setText("Brightness: " + newVal.intValue() + "%");
                    controller.logEvent(device.getDeviceId() + " brightness set to " + newVal.intValue() + "%");
                    updatePowerLabels();
                });
                specificControls.getChildren().addAll(brightnessLabel, brightnessSlider);
            }
            else if (device instanceof Thermostat) {
                Thermostat thermostat = (Thermostat) device;
                Label tempLabel = new Label("Target: " + String.format("%.1f", thermostat.getTargetTemperature()) + "°C");
                tempLabel.setStyle("-fx-font-weight: bold;");
                Slider tempSlider = new Slider(10, 35, thermostat.getTargetTemperature());
                tempSlider.setShowTickLabels(true);
                tempSlider.setShowTickMarks(true);
                tempSlider.setMajorTickUnit(5);
                tempSlider.valueProperty().addListener((obs, old, newVal) -> {
                    thermostat.setTargetTemperature(newVal.doubleValue());
                    tempLabel.setText("Target: " + String.format("%.1f", newVal.doubleValue()) + "°C");
                    controller.logEvent(device.getDeviceId() + " temperature set to " + String.format("%.1f", newVal.doubleValue()) + "°C");
                });
                specificControls.getChildren().addAll(tempLabel, tempSlider);
            }
            else if (device instanceof SmartTV) {
                SmartTV tv = (SmartTV) device;
                Label volLabel = new Label("Volume: " + tv.getVolume());
                Slider volSlider = new Slider(0, 100, tv.getVolume());
                volSlider.valueProperty().addListener((obs, old, newVal) -> {
                    tv.setVolume(newVal.intValue());
                    volLabel.setText("Volume: " + newVal.intValue());
                });
                
                Label chanLabel = new Label("Channel: " + tv.getChannel());
                Spinner<Integer> chanSpinner = new Spinner<>(1, 999, tv.getChannel());
                chanSpinner.valueProperty().addListener((obs, old, newVal) -> {
                    tv.setChannel(newVal);
                    chanLabel.setText("Channel: " + newVal);
                });
                
                specificControls.getChildren().addAll(volLabel, volSlider, chanLabel, chanSpinner);
            }
            else if (device instanceof SmartSpeaker) {
                SmartSpeaker speaker = (SmartSpeaker) device;
                Label volLabel = new Label("Volume: " + speaker.getVolume());
                Slider volSlider = new Slider(0, 100, speaker.getVolume());
                volSlider.valueProperty().addListener((obs, old, newVal) -> {
                    speaker.setVolume(newVal.intValue());
                    volLabel.setText("Volume: " + newVal.intValue());
                });
                specificControls.getChildren().addAll(volLabel, volSlider);
            }
            else if (device instanceof DoorLock) {
                DoorLock lock = (DoorLock) device;
                Button lockBtn = new Button(lock.isLocked() ? "🔓 Unlock" : "🔒 Lock");
                lockBtn.setStyle("-fx-font-size: 14px;");
                lockBtn.setOnAction(e -> {
                    if (lock.isLocked()) {
                        lock.unlock();
                        controller.logEvent(device.getDeviceId() + " unlocked");
                    } else {
                        lock.lock();
                        controller.logEvent(device.getDeviceId() + " locked");
                    }
                    showDeviceDetails(deviceLabel);
                });
                specificControls.getChildren().add(lockBtn);
            }
            else if (device instanceof GarageDoor) {
                GarageDoor door = (GarageDoor) device;
                Button doorBtn = new Button(door.isOpen() ? "⬇ Close" : "⬆ Open");
                doorBtn.setStyle("-fx-font-size: 14px;");
                doorBtn.setOnAction(e -> {
                    if (door.isOpen()) {
                        door.close();
                        controller.logEvent(device.getDeviceId() + " closed");
                    } else {
                        door.open();
                        controller.logEvent(device.getDeviceId() + " opened");
                    }
                    showDeviceDetails(deviceLabel);
                });
                specificControls.getChildren().add(doorBtn);
            }
            else if (device instanceof SensorDevice) {
                SensorDevice sensor = (SensorDevice) device;
                Label sensorStatus = new Label("Status: " + (sensor.isTriggered() ? "⚠️ TRIGGERED" : "✓ Normal"));
                sensorStatus.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                
                Button triggerBtn = new Button("Simulate Event");
                triggerBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
                triggerBtn.setOnAction(e -> {
                    sensor.simulateEvent();
                    controller.logEvent(device.getDeviceId() + " event simulated");
                    showDeviceDetails(deviceLabel);
                });
                
                Button resetBtn = new Button("Reset Sensor");
                resetBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
                resetBtn.setOnAction(e -> {
                    sensor.resetSensor();
                    controller.logEvent(device.getDeviceId() + " reset");
                    showDeviceDetails(deviceLabel);
                });
                
                specificControls.getChildren().addAll(sensorStatus, triggerBtn, resetBtn);
            }
            
            Label energyInfo = new Label(String.format(
                "Current Power: %.4f kW | Total Energy Used: %.6f kWh", 
                device.getPowerConsumption(), device.getEnergyUsed()));
            energyInfo.setStyle("-fx-font-style: italic; -fx-font-size: 12px;");
            
            deviceDetailsPane.getChildren().addAll(titleLabel, statusLabel, controlBox, 
                                                   new Separator(), specificControls, 
                                                   new Separator(), energyInfo);
            
        } catch (Exception e) {
            controller.logEvent("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void updateDeviceDetailsDisplay(SmartDevice device) {
        // Find and update status label
        if (deviceDetailsPane.getChildren().size() > 1) {
            Label statusLabel = (Label) deviceDetailsPane.getChildren().get(1);
            statusLabel.setText(device.getStatus());
        }
        
        // Update energy info label (usually last child)
        if (deviceDetailsPane.getChildren().size() > 0) {
            for (int i = deviceDetailsPane.getChildren().size() - 1; i >= 0; i--) {
                if (deviceDetailsPane.getChildren().get(i) instanceof Label) {
                    Label label = (Label) deviceDetailsPane.getChildren().get(i);
                    if (label.getText().contains("Current Power")) {
                        label.setText(String.format(
                            "Current Power: %.4f kW | Total Energy Used: %.6f kWh", 
                            device.getPowerConsumption(), device.getEnergyUsed()));
                        break;
                    }
                }
            }
        }
    }
    
    private void updatePowerLabels() {
        Platform.runLater(() -> {
            double power = controller.getHome().getTotalPowerConsumption();
            double energy = controller.getHome().getTotalEnergyUsed();
            powerLabel.setText(String.format("Power: %.3f kW", power));
            energyLabel.setText(String.format("Total Energy: %.3f kWh", energy));
        });
    }
    
    private void updateEventLog() {
        Platform.runLater(() -> {
            List<String> logs = controller.getEventLog();
            StringBuilder sb = new StringBuilder();
            // Show last 50 events
            for (int i = Math.max(0, logs.size() - 50); i < logs.size(); i++) {
                sb.append(logs.get(i)).append("\n");
            }
            eventLogArea.setText(sb.toString());
            eventLogArea.setScrollTop(Double.MAX_VALUE);
        });
    }
    
    private void startUIUpdater() {
        uiUpdateTimer = new Timer(true);
        uiUpdateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updatePowerLabels();
                updateEventLog();
                
                // Auto-refresh currently displayed device details
                if (currentlyDisplayedDeviceLabel != null) {
                    Platform.runLater(() -> {
                        try {
                            String deviceId = currentlyDisplayedDeviceLabel.split(" - ")[1];
                            SmartDevice device = controller.getHome().findDeviceById(deviceId);
                            updateDeviceDetailsDisplay(device);
                        } catch (Exception e) {
                            // Device might have been removed, ignore
                        }
                    });
                }
            }
        }, 500, 1000); // Update every 1 second MOCHKLA !!!!
    }
    
    private void startDashboardUpdater() {
        dashboardUpdateTimer = new Timer(true);
        dashboardUpdateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateEnergyChart();
                updateDeviceBreakdown();
            }
        }, 2000, 5000); // Update dashboard every 5 seconds MOCHKLA !!!!
    }
    
    private void stopTimers() {
        if (uiUpdateTimer != null) {
            uiUpdateTimer.cancel();
        }
        if (dashboardUpdateTimer != null) {
            dashboardUpdateTimer.cancel();
        }
    }
}