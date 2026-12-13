package com.gymfuerza;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/MainView.fxml"));
        Scene scene = new Scene(root, 1080, 620);

        stage.setTitle("GymFuerza - Gestión de Planes de Entrenamiento (DSY1102)");
        stage.setScene(scene);
        stage.show();
    }
}
