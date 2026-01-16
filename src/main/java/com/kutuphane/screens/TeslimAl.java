package com.kutuphane.screens;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import com.kutuphane.db.DatabaseConnection;
import com.kutuphane.models.OduncKayit;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TeslimAl {
    private Stage stage;
    private int kullaniciId;
    private TableView<OduncKayit> table;
    private ObservableList<OduncKayit> oduncListesi;

    public TeslimAl(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
        this.oduncListesi = FXCollections.observableArrayList();
    }

    public Scene getScene() {

        // =================== tableview ===================

        Label title = new Label("Kitap Teslim Al");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // filtreleme alanları
        TextField uyeFiltre = new TextField();
        uyeFiltre.setPromptText("Üye Adı Filtrele");

        TextField kitapFiltre = new TextField();
        kitapFiltre.setPromptText("Kitap Adı Filtrele");

        DatePicker tarihFiltre = new DatePicker();
        tarihFiltre.setPromptText("Tarih Filtrele");

        Button filtreBtn = new Button("Filtrele");
        Button temizleBtn = new Button("Temizle");

        table = new TableView<>();

        TableColumn<OduncKayit, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("oduncId"));

        TableColumn<OduncKayit, String> uyeCol = new TableColumn<>("Üye");
        uyeCol.setCellValueFactory(new PropertyValueFactory<>("uyeAdi"));

        TableColumn<OduncKayit, String> kitapCol = new TableColumn<>("Kitap");
        kitapCol.setCellValueFactory(new PropertyValueFactory<>("kitapAdi"));

        TableColumn<OduncKayit, String> oduncCol = new TableColumn<>("Ödünç Tarihi");
        oduncCol.setCellValueFactory(new PropertyValueFactory<>("oduncTarihi"));

        TableColumn<OduncKayit, String> sonCol = new TableColumn<>("Son Teslim");
        sonCol.setCellValueFactory(new PropertyValueFactory<>("sonTeslimTarihi"));

        table.getColumns().addAll(idCol, uyeCol, kitapCol, oduncCol, sonCol);
        table.setItems(oduncListesi);

        Label tarihLabel = new Label("Teslim Tarihi:");
        DatePicker datePicker = new DatePicker(LocalDate.now());

        Button teslimBtn = new Button("Teslim Al");
        teslimBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 14px;");

        Button geriBtn = new Button("Geri");

        Label mesaj = new Label();

        // =================== handlers ===================

        filtreBtn.setOnAction(e -> {
            loadAktifOdunclerFiltreli(uyeFiltre.getText(), kitapFiltre.getText(), tarihFiltre.getValue());
        });

        temizleBtn.setOnAction(e -> {
            uyeFiltre.clear();
            kitapFiltre.clear();
            tarihFiltre.setValue(null);
            loadAktifOduncler();
        });

        // teslim alma işlevi
        teslimBtn.setOnAction(e -> {
            OduncKayit selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                mesaj.setText("Lütfen bir kayıt seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                // teslim alma işlevi procedure çağrısı sp_KitapTeslimAl(?, ?) ile gerçekleşir
                CallableStatement stmt = conn.prepareCall("{CALL sp_KitapTeslimAl(?, ?)}");
                stmt.setInt(1, selected.getOduncId());
                stmt.setDate(2, Date.valueOf(datePicker.getValue()));
                stmt.execute();

                // son teslim kontrolu & ceza hesaplama
                LocalDate sonTeslim = LocalDate.parse(selected.getSonTeslimTarihi());
                LocalDate teslimTarihi = datePicker.getValue();

                if (teslimTarihi.isAfter(sonTeslim)) {
                    long gecikmeGunu = java.time.temporal.ChronoUnit.DAYS.between(sonTeslim, teslimTarihi);
                    double ceza = gecikmeGunu * 5.0;
                    mesaj.setText(
                            "Kitap teslim alındı! " + gecikmeGunu + " gün gecikme, " + ceza + " TL ceza eklendi.");
                } else {
                    mesaj.setText("Kitap başarıyla teslim alındı !");
                }
                mesaj.setStyle("-fx-text-fill: green;");

                loadAktifOduncler();

            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }

        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        loadAktifOduncler();

        // =================== layout ===================

        HBox filtreBox = new HBox(10, uyeFiltre, kitapFiltre, tarihFiltre, filtreBtn, temizleBtn);

        HBox tarihBox = new HBox(10, tarihLabel, datePicker);
        HBox btnBox = new HBox(10, teslimBtn, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, filtreBox, table, tarihBox, btnBox, mesaj);

        return new Scene(root, 900, 600);
    }

    /**
     * aktif ödünç kayıtlarını yükler,
     */
    private void loadAktifOduncler() {
        oduncListesi.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {

            // ODUNC tablosu ile UYE ve KITAP tablolarını joinleyerek,
            // eşleşen kayıtları alır,
            // sadece teslim edilmemiş, TeslimTarihi NULL olan kayıtları getirir
            String sql = "SELECT o.OduncID, u.Ad, u.Soyad, k.KitapAdi, o.OduncTarihi, o.SonTeslimTarihi " +
                    "FROM ODUNC o " +
                    "JOIN UYE u ON o.UyeID = u.UyeID " +
                    "JOIN KITAP k ON o.KitapID = k.KitapID " +
                    "WHERE o.TeslimTarihi IS NULL";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                oduncListesi.add(new OduncKayit(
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

    /**
     * aktif ödünç kayıtlarını filtreleyerek yükler,
     * 
     * @param uyeAdi
     * @param kitapAdi
     * @param tarih
     */
    private void loadAktifOdunclerFiltreli(String uyeAdi, String kitapAdi, java.time.LocalDate tarih) {
        oduncListesi.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT o.OduncID, u.Ad, u.Soyad, k.KitapAdi, o.OduncTarihi, o.SonTeslimTarihi ");
            sql.append("FROM ODUNC o ");
            sql.append("JOIN UYE u ON o.UyeID = u.UyeID ");
            sql.append("JOIN KITAP k ON o.KitapID = k.KitapID ");
            sql.append("WHERE o.TeslimTarihi IS NULL");

            if (uyeAdi != null && !uyeAdi.isEmpty()) {
                sql.append(" AND (u.Ad LIKE '%" + uyeAdi + "%' OR u.Soyad LIKE '%" + uyeAdi + "%')");
            }
            if (kitapAdi != null && !kitapAdi.isEmpty()) {
                sql.append(" AND k.KitapAdi LIKE '%" + kitapAdi + "%'");
            }
            if (tarih != null) {
                sql.append(" AND o.OduncTarihi = '" + tarih.toString() + "'");
            }

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql.toString());
            while (rs.next()) {
                oduncListesi.add(new OduncKayit(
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