package com.kutuphane.screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainMenu {
    private Stage stage;
    private int kullaniciId;
    private String kullaniciAdi;
    private String rol;

    public MainMenu(Stage stage, int kullaniciId, String kullaniciAdi, String rol) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
        this.kullaniciAdi = kullaniciAdi;
        this.rol = rol;
    }

    public Scene getScene() {
        Label welcomeLabel = new Label("Hoş geldiniz, " + kullaniciAdi + " (" + rol + ")");
        welcomeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // =================== butonlar ===================

        Button uyeBtn = new Button("Üye Yönetimi");
        Button kitapBtn = new Button("Kitap Yönetimi");
        Button oduncBtn = new Button("Ödünç Ver");
        Button teslimBtn = new Button("Kitap Teslim Al");
        Button cezaBtn = new Button("Ceza Görüntüle");
        Button raporBtn = new Button("Raporlar");
        Button cikisBtn = new Button("Çıkış");
        Button dinamikBtn = new Button("Dinamik Sorgu");
        Button kategoriBtn = new Button("Kategori Yönetimi");
        Button islemKayitlariBtn = new Button("İşlem Kayıtları");

        String buttonStyle = "-fx-min-width: 200px; -fx-min-height: 40px; -fx-font-size: 14px;";
        uyeBtn.setStyle(buttonStyle);
        kitapBtn.setStyle(buttonStyle);
        oduncBtn.setStyle(buttonStyle);
        teslimBtn.setStyle(buttonStyle);
        cezaBtn.setStyle(buttonStyle);
        raporBtn.setStyle(buttonStyle);
        dinamikBtn.setStyle(buttonStyle);
        kategoriBtn.setStyle(buttonStyle);
        islemKayitlariBtn.setStyle(buttonStyle);

        cikisBtn.setStyle(buttonStyle + "-fx-background-color: #f44336; -fx-text-fill: white;");

        // =================== handlers ===================

        // üye yönetimi
        uyeBtn.setOnAction(e -> {
            UyeYonetimi uyeYonetimi = new UyeYonetimi(stage, kullaniciId);
            stage.setScene(uyeYonetimi.getScene());
        });

        // kitap yönetimi
        kitapBtn.setOnAction(e -> {
            KitapYonetimi kitapYonetimi = new KitapYonetimi(stage, kullaniciId);
            stage.setScene(kitapYonetimi.getScene());
        });

        // ödünç verme
        oduncBtn.setOnAction(e -> {
            OduncVer oduncVer = new OduncVer(stage, kullaniciId);
            stage.setScene(oduncVer.getScene());
        });

        // teslim alma
        teslimBtn.setOnAction(e -> {
            TeslimAl teslimAl = new TeslimAl(stage, kullaniciId);
            stage.setScene(teslimAl.getScene());
        });

        // ceza gönüntüleme
        cezaBtn.setOnAction(e -> {
            CezaGoruntule cezaGoruntule = new CezaGoruntule(stage, kullaniciId);
            stage.setScene(cezaGoruntule.getScene());
        });

        // raporlar
        raporBtn.setOnAction(e -> {
            Raporlar raporlar = new Raporlar(stage, kullaniciId);
            stage.setScene(raporlar.getScene());
        });

        // dinamik sorgu
        dinamikBtn.setOnAction(e -> {
            DinamikSorgu dinamikSorgu = new DinamikSorgu(stage, kullaniciId);
            stage.setScene(dinamikSorgu.getScene());
        });

        // kategori yönetimi
        kategoriBtn.setOnAction(e -> {
            KategoriYonetimi kategoriYonetimi = new KategoriYonetimi(stage, kullaniciId);
            stage.setScene(kategoriYonetimi.getScene());
        });

        // işlem kayıtları
        islemKayitlariBtn.setOnAction(e -> {
            IslemKayitlari islemKayitlari = new IslemKayitlari(stage, kullaniciId);
            stage.setScene(islemKayitlari.getScene());
        });

        cikisBtn.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen(stage);
            stage.setScene(loginScreen.getScene());
        });

        // =================== layout ===================

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.getChildren().addAll(welcomeLabel, uyeBtn, kitapBtn, oduncBtn, teslimBtn, cezaBtn, raporBtn, dinamikBtn,
                kategoriBtn, islemKayitlariBtn, cikisBtn);

        return new Scene(root, 800, 600);
    }
}