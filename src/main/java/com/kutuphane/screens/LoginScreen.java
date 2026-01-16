package com.kutuphane.screens;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.kutuphane.db.DatabaseConnection;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginScreen {
    private Stage stage;

    public LoginScreen(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {

        // =================== input values ===================

        // başlık
        Label titleLabel = new Label("Kütüphane Yönetim Sistemi");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // kullanıcı adı
        Label userLabel = new Label("Kullanıcı Adı:");
        TextField userField = new TextField();
        userField.setPromptText("Kullanıcı adınızı girin");
        userField.setMaxWidth(250);

        // şifre
        Label passLabel = new Label("Şifre:");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Şifrenizi girin");
        passField.setMaxWidth(250);

        // giriş butonu
        Button loginBtn = new Button("Giriş Yap");
        loginBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");

        Label messageLabel = new Label();

        // =================== handlers ===================

        // kullanıcı giriş işlemini kontrol eder 
        loginBtn.setOnAction(e -> {
            String username = userField.getText();
            String password = passField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Kullanıcı adı ve şifre boş olamaz !");
                messageLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            // veritabanı bağlantısı yapılır, ardından girilen verileri kontrol eder
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT * FROM KULLANICI WHERE KullaniciAdi = ? AND Sifre = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    int kullaniciId = rs.getInt("KullaniciID");
                    String rol = rs.getString("Rol");

                    MainMenu mainMenu = new MainMenu(stage, kullaniciId, username, rol);
                    stage.setScene(mainMenu.getScene());
                } else {
                    messageLabel.setText("Kullanıcı adı veya şifre hatalı !");
                    messageLabel.setStyle("-fx-text-fill: red;");
                }
            } catch (SQLException ex) {
                messageLabel.setText("Veritabanı hatası: " + ex.getMessage());
                messageLabel.setStyle("-fx-text-fill: red;");
            }
        });

        // =================== layout ===================

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.getChildren().addAll(titleLabel, userLabel, userField, passLabel, passField, loginBtn, messageLabel);

        return new Scene(root, 800, 600);
    }
}