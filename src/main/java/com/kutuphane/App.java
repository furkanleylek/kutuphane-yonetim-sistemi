package com.kutuphane;

import com.kutuphane.screens.LoginScreen;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    
    @Override
    public void start(Stage stage) {
        LoginScreen loginScreen = new LoginScreen(stage);
        stage.setTitle("Kütüphane Yönetim Sistemi");
        stage.setScene(loginScreen.getScene());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}