package com.kutuphane.screens;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import com.kutuphane.db.DatabaseConnection;
import com.kutuphane.models.Ceza;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CezaGoruntule {
    private final Stage stage;
    private final int kullaniciId;

    public CezaGoruntule(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
    }

    public Scene getScene() {
        Label title = new Label("Ceza Görüntüle");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // üye filtreleme
        Label uyeLabel = new Label("Üye Filtrele:");
        ComboBox<String> uyeCombo = new ComboBox<>();
        uyeCombo.getItems().add("Tümü");
        loadUyeler(uyeCombo);
        uyeCombo.setValue("Tümü");

        // tarih arağılı filtreleme
        Label basLabel = new Label("Başlangıç:");
        DatePicker basTarih = new DatePicker();
        Label bitLabel = new Label("Bitiş:");
        DatePicker bitTarih = new DatePicker();

        // =================== tableview ===================
        TableView<Ceza> table = new TableView<>();
        ObservableList<Ceza> cezaListesi = FXCollections.observableArrayList();

        TableColumn<Ceza, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("cezaId"));

        TableColumn<Ceza, String> uyeCol = new TableColumn<>("Üye");
        uyeCol.setCellValueFactory(new PropertyValueFactory<>("uyeAdi"));

        TableColumn<Ceza, String> kitapCol = new TableColumn<>("Kitap");
        kitapCol.setCellValueFactory(new PropertyValueFactory<>("kitapAdi"));

        TableColumn<Ceza, Integer> gunCol = new TableColumn<>("Gecikme Günü");
        gunCol.setCellValueFactory(new PropertyValueFactory<>("gecikmeGunu"));

        TableColumn<Ceza, Double> tutarCol = new TableColumn<>("Tutar (TL)");
        tutarCol.setCellValueFactory(new PropertyValueFactory<>("tutar"));

        TableColumn<Ceza, String> tarihCol = new TableColumn<>("Tarih");
        tarihCol.setCellValueFactory(new PropertyValueFactory<>("tarih"));

        table.getColumns().addAll(idCol, uyeCol, kitapCol, gunCol, tutarCol, tarihCol);
        table.setItems(cezaListesi);

        Label toplamLabel = new Label("Toplam: 0.00 TL");
        toplamLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button filtreBtn = new Button("Filtrele");

        Button geriBtn = new Button("Geri");

        // =================== handlers ===================

        filtreBtn.setOnAction(e -> {
            loadCezalar(cezaListesi, uyeCombo.getValue(), basTarih.getValue(), bitTarih.getValue(), toplamLabel);
        });

        uyeCombo.setOnAction(e -> {
            loadCezalar(cezaListesi, uyeCombo.getValue(), basTarih.getValue(), bitTarih.getValue(), toplamLabel);
        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        loadCezalar(cezaListesi, "Tümü", null, null, toplamLabel);

        // =================== layout ===================

        HBox filterBox = new HBox(10, uyeLabel, uyeCombo, basLabel, basTarih, bitLabel, bitTarih, filtreBtn);
        HBox btnBox = new HBox(10, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, filterBox, table, toplamLabel, btnBox);

        return new Scene(root, 900, 600);
    }

    /*
     * UYE tablosundan üyeleri yükler,
     * ComboBox'a(dropdown menu) ekler,
     * 
     * @return void
     */
    private void loadUyeler(ComboBox<String> combo) {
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

    /*
     * CEZA tablosundan cezaları yükler,
     * verilen üye filtresine göre,
     * 
     * @return void
     */
    private void loadCezalar(ObservableList<Ceza> liste, String uyeFiltre, LocalDate basTarih, LocalDate bitTarih,
            Label toplamLabel) {
        liste.clear();
        double toplam = 0;

        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT c.CezaID, u.Ad, u.Soyad, k.KitapAdi, c.GecikmeGunu, c.Tutar, c.OlusturmaTarihi ");
            sql.append("FROM CEZA c ");
            sql.append("JOIN UYE u ON c.UyeID = u.UyeID ");
            sql.append("JOIN ODUNC o ON c.OduncID = o.OduncID ");
            sql.append("JOIN KITAP k ON o.KitapID = k.KitapID WHERE 1=1");

            if (uyeFiltre != null && !uyeFiltre.equals("Tümü")) {
                int uyeId = Integer.parseInt(uyeFiltre.split(" - ")[0]);
                sql.append(" AND c.UyeID = " + uyeId);
            }
            if (basTarih != null) {
                sql.append(" AND c.OlusturmaTarihi >= '" + basTarih.toString() + "'");
            }
            if (bitTarih != null) {
                sql.append(" AND c.OlusturmaTarihi <= '" + bitTarih.toString() + "'");
            }

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql.toString());

            while (rs.next()) {
                double tutar = rs.getDouble("Tutar");
                toplam += tutar;

                liste.add(new Ceza(
                        rs.getInt("CezaID"),
                        rs.getString("Ad") + " " + rs.getString("Soyad"),
                        rs.getString("KitapAdi"),
                        rs.getInt("GecikmeGunu"),
                        tutar,
                        rs.getString("OlusturmaTarihi")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        toplamLabel.setText("Toplam: " + String.format("%.2f", toplam) + " TL");
    }
}