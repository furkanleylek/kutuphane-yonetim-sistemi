package com.kutuphane.screens;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.kutuphane.db.DatabaseConnection;
import com.kutuphane.models.OduncKayit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OduncVer {
    private Stage stage;
    private int kullaniciId;

    public OduncVer(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
    }

    public Scene getScene() {
        Label title = new Label("Ödünç Ver");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // =================== tableview ===================

        // Üye seçimi
        Label uyeLabel = new Label("Üye Seç:");
        ComboBox<String> uyeCombo = new ComboBox<>();
        loadUyeler(uyeCombo);

        // Kitap seçimi
        Label kitapLabel = new Label("Kitap Seç:");
        ComboBox<String> kitapCombo = new ComboBox<>();
        loadKitaplar(kitapCombo);

        // Mevcut adet gösterimi
        Label mevcutLabel = new Label("Mevcut Adet: -");

        // Ödünç Ver butonu
        Button oduncBtn = new Button("Ödünç Ver");
        oduncBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");

        Button geriBtn = new Button("Geri");

        Label mesaj = new Label();

        // Aktif ödünçler tablosu
        Label aktifLabel = new Label("Aktif Ödünçler: ");
        aktifLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TableView<OduncKayit> table = new TableView<>();
        ObservableList<OduncKayit> oduncListesi = FXCollections.observableArrayList();

        TableColumn<OduncKayit, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("oduncId"));

        TableColumn<OduncKayit, String> uyeCol = new TableColumn<>("Üye");
        uyeCol.setCellValueFactory(new PropertyValueFactory<>("uyeAdi"));

        TableColumn<OduncKayit, String> kitapCol = new TableColumn<>("Kitap");
        kitapCol.setCellValueFactory(new PropertyValueFactory<>("kitapAdi"));

        TableColumn<OduncKayit, String> tarihCol = new TableColumn<>("Ödünç Tarihi");
        tarihCol.setCellValueFactory(new PropertyValueFactory<>("oduncTarihi"));

        TableColumn<OduncKayit, String> sonCol = new TableColumn<>("Son Teslim");
        sonCol.setCellValueFactory(new PropertyValueFactory<>("sonTeslimTarihi"));

        // =================== handlers ===================

        kitapCombo.setOnAction(e -> {
            String selected = kitapCombo.getValue();
            if (selected != null) {
                int kitapId = Integer.parseInt(selected.split(" - ")[0]);
                int mevcut = getMevcutAdet(kitapId);
                mevcutLabel.setText("Mevcut Adet: " + mevcut);
            }
        });

        table.getColumns().addAll(idCol, uyeCol, kitapCol, tarihCol, sonCol);
        table.setItems(oduncListesi);

        loadAktifOduncler(oduncListesi);

        // ödünç verme işlemini gerçekleştirir
        oduncBtn.setOnAction(e -> {
            if (uyeCombo.getValue() == null || kitapCombo.getValue() == null) {
                mesaj.setText("Lütfen üye ve kitap seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }

            int uyeId = Integer.parseInt(uyeCombo.getValue().split(" - ")[0]);
            int kitapId = Integer.parseInt(kitapCombo.getValue().split(" - ")[0]);

            // sp_YeniOduncVer adlı stored procedure çağrılır
            try (Connection conn = DatabaseConnection.getConnection()) {
                CallableStatement stmt = conn.prepareCall("{CALL sp_YeniOduncVer(?, ?, ?)}");
                stmt.setInt(1, uyeId);
                stmt.setInt(2, kitapId);
                stmt.setInt(3, kullaniciId);
                stmt.execute();

                mesaj.setText("Kitap başarıyla ödünç verildi !");
                mesaj.setStyle("-fx-text-fill: green;");

                loadAktifOduncler(oduncListesi);
                loadKitaplar(kitapCombo);

            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        // =================== layout ===================

        HBox uyeBox = new HBox(10, uyeLabel, uyeCombo);
        HBox kitapBox = new HBox(10, kitapLabel, kitapCombo, mevcutLabel);
        HBox btnBox = new HBox(10, oduncBtn, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, uyeBox, kitapBox, btnBox, mesaj, aktifLabel, table);

        return new Scene(root, 900, 600);
    }

    /**
     * UYE tablosundan üyeleri yükler,
     * dropdown menuye ekler,
     */
    private void loadUyeler(ComboBox<String> combo) {
        combo.getItems().clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT UyeID, Ad, Soyad FROM UYE";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                combo.getItems().add(rs.getInt("UyeID") + " - " + rs.getString("Ad") + " " + rs.getString("Soyad"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * KITAP tablosundan mevcut kitapları yükler,
     * dropdown menuye ekler,
     */
    private void loadKitaplar(ComboBox<String> combo) {
        combo.getItems().clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT KitapID, KitapAdi, MevcutAdet FROM KITAP WHERE MevcutAdet > 0";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                combo.getItems().add(rs.getInt("KitapID") + " - " + rs.getString("KitapAdi"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * KITAP tablosundan KitapID'ye göre mevcut adeti döndürür.
     */
    private int getMevcutAdet(int kitapId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT MevcutAdet FROM KITAP WHERE KitapID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, kitapId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("MevcutAdet");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    /**
     * ODUNC tablosundan aktif ödünç kayıtlarını yükler,
     * ODUNC tablosu ile UYE tablosunu ve KITAP tablosunu birleştirir,
     * ODUNC tablosundaki TeslimTarihi NULL olan kayıtları getirir.
     */
    private void loadAktifOduncler(ObservableList<OduncKayit> liste) {
        liste.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT o.OduncID, u.Ad, u.Soyad, k.KitapAdi, o.OduncTarihi, o.SonTeslimTarihi " +
                    "FROM ODUNC o " +
                    "JOIN UYE u ON o.UyeID = u.UyeID " +
                    "JOIN KITAP k ON o.KitapID = k.KitapID " +
                    "WHERE o.TeslimTarihi IS NULL";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                liste.add(new OduncKayit(
                        rs.getInt("OduncID"),
                        rs.getString("Ad") + " " + rs.getString("Soyad"),
                        rs.getString("KitapAdi"),
                        rs.getString("OduncTarihi"),
                        rs.getString("SonTeslimTarihi"),
                        null));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}