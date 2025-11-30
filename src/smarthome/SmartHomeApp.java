package smarthome;

import javafx.application.Application;
import javafx.stage.Stage;
import smarthome.controller.CentralController;
import smarthome.ui.SmartHomeUI;

public class SmartHomeApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        CentralController controller = new CentralController();
        SmartHomeUI ui = new SmartHomeUI(controller);
        ui.start(primaryStage);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
