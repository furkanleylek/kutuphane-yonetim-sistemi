package com.kutuphane.screens;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.kutuphane.db.DatabaseConnection;
import com.kutuphane.models.IslemKayit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class IslemKayitlari {

    private Stage stage;
    private int kullaniciId;
    private TableView<IslemKayit> table;
    private ObservableList<IslemKayit> kayitListesi;

    public IslemKayitlari(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
        this.kayitListesi = FXCollections.observableArrayList();
    }

    public Scene getScene() {

        Label title = new Label("İşlem Kayıtları");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        table = new TableView<>();

        // =================== tableview ===================

        TableColumn<IslemKayit, Integer> idCol = new TableColumn<>("Log ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("logId"));

        TableColumn<IslemKayit, String> turCol = new TableColumn<>("İşlem Türü");
        turCol.setCellValueFactory(new PropertyValueFactory<>("islemTuru"));

        TableColumn<IslemKayit, String> tipCol = new TableColumn<>("İşlem Tipi");
        tipCol.setCellValueFactory(new PropertyValueFactory<>("islemTipi"));

        TableColumn<IslemKayit, String> aciklamaCol = new TableColumn<>("Açıklama");
        aciklamaCol.setCellValueFactory(new PropertyValueFactory<>("aciklama"));
        aciklamaCol.setMinWidth(300);

        TableColumn<IslemKayit, String> zamanCol = new TableColumn<>("Tarih");
        zamanCol.setCellValueFactory(new PropertyValueFactory<>("islemZamani"));

        table.getColumns().addAll(idCol, turCol, tipCol, aciklamaCol, zamanCol);
        table.setItems(kayitListesi);

        Button yenileBtn = new Button("Yenile");
        Button geriBtn = new Button("Geri");

        // =================== handlers ===================

        yenileBtn.setOnAction(e -> loadKayitlar());

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        loadKayitlar();

        // =================== layout ===================

        HBox btnBox = new HBox(10, yenileBtn, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, table, btnBox);

        return new Scene(root, 900, 600);
    }

    /**
     * işlem kayıtlarını veritabanından yükler, sıralar
     * tabloya ekler
     * -- NOT -- veritabanı kısmında islemkayitları verileri trigger ile
     * oluşur .
     */
    private void loadKayitlar() {
        kayitListesi.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT LogID, TabloAdi, IslemTipi, Aciklama, IslemZamani FROM LOG_ISLEM ORDER BY IslemZamani DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                kayitListesi.add(new IslemKayit(
                        rs.getInt("LogID"),
                        rs.getString("IslemTipi"),
                        rs.getString("TabloAdi"),
                        rs.getString("Aciklama"),
                        rs.getString("IslemZamani")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
