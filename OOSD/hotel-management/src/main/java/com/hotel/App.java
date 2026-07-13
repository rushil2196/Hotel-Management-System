package com.hotel;

import com.hotel.controller.HotelController;
import com.hotel.data.DataHandler;
import com.hotel.service.HotelService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        DataHandler dataHandler = new DataHandler();
        HotelService hotelService = new HotelService();
        HotelController controller = new HotelController(dataHandler, hotelService);

        Scene scene = new Scene(controller.getView(), 800, 600);
        
        try {
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles.css")).toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load styles.css");
        }

        stage.setTitle("Hotel Management System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
