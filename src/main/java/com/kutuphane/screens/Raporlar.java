package com.kutuphane.screens;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import com.kutuphane.db.DatabaseConnection;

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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Raporlar {
    private Stage stage;
    private int kullaniciId;

    public Raporlar(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
    }

    public Scene getScene() {

        // =================== tableview ===================

        Label title = new Label("Raporlar");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // rapor türü seçimi için kullanılır
        ComboBox<String> raporCombo = new ComboBox<>();
        raporCombo.getItems().addAll(
                "Tarih Aralığına Göre Ödünç Raporu",
                "Geciken Kitaplar Raporu",
                "En Çok Ödünç Alınan Kitaplar",
                "Üye Özet Raporu",
                "En Aktif Üyeler",
                "En Çok Ceza Alan Üyeler");
        raporCombo.setPromptText("Rapor Seçin");

        // tarih filtreleri
        Label basLabel = new Label("Başlangıç: ");
        DatePicker basTarih = new DatePicker(LocalDate.now().minusMonths(1));

        Label bitLabel = new Label("Bitiş: ");
        DatePicker bitTarih = new DatePicker(LocalDate.now());

        Button raporBtn = new Button("Rapor Oluştur");
        raporBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        Button geriBtn = new Button("Geri");

        // sonuçların gösterileceği tablo
        TableView<ObservableList<String>> table = new TableView<>();

        Label mesaj = new Label();

        // =================== handlers ===================

        // seçilen ilgili raporu oluşturur
        raporBtn.setOnAction(e -> {
            String seciliRapor = raporCombo.getValue();
            if (seciliRapor == null) {
                mesaj.setText("Lütfen bir rapor seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }

            table.getColumns().clear();
            table.getItems().clear();

            switch (seciliRapor) {
                case "Tarih Aralığına Göre Ödünç Raporu":
                    oduncRaporu(table, basTarih.getValue(), bitTarih.getValue());
                    break;
                case "Geciken Kitaplar Raporu":
                    gecikenRaporu(table);
                    break;
                case "En Çok Ödünç Alınan Kitaplar":
                    enCokOduncRaporu(table, basTarih.getValue(), bitTarih.getValue());
                    break;
                case "Üye Özet Raporu":
                    uyeOzetRaporu(table);
                    break;
                case "En Aktif Üyeler":
                    enAktifUyeler(table);
                    break;
                case "En Çok Ceza Alan Üyeler":
                    enCokCezaAlanlar(table);
                    break;
            }
            mesaj.setText("");
        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        // =================== layout ===================

        HBox filterBox = new HBox(10, raporCombo, basLabel, basTarih, bitLabel, bitTarih, raporBtn);
        HBox btnBox = new HBox(10, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, filterBox, table, mesaj, btnBox);

        return new Scene(root, 1000, 600);
    }

    /**
     * ilgili tarih aralığındaki ödünç raporunu oluşturur
     * 
     * @param table
     * @param bas
     * @param bit
     */
    private void oduncRaporu(TableView<ObservableList<String>> table, LocalDate bas, LocalDate bit) {
        // Kolonlar
        String[] kolonlar = { "Üye", "Kitap", "Ödünç Tarihi", "Son Teslim", "Teslim Tarihi", "Durum" };
        for (int i = 0; i < kolonlar.length; i++) {
            final int idx = i;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(kolonlar[i]);
            col.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get(idx)));
            col.setMinWidth(120);
            table.getColumns().add(col);
        }

        // ODUNC tablosu ile UYE VE KITAP tablolarını joinleyerek raporu oluşturur,
        // parametre ile gelen tarih aralığını kullanır
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT u.Ad, u.Soyad, k.KitapAdi, o.OduncTarihi, o.SonTeslimTarihi, o.TeslimTarihi " +
                    "FROM ODUNC o " +
                    "JOIN UYE u ON o.UyeID = u.UyeID " +
                    "JOIN KITAP k ON o.KitapID = k.KitapID " +
                    "WHERE o.OduncTarihi BETWEEN ? AND ? " +
                    "ORDER BY o.OduncTarihi DESC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(bas));
            stmt.setDate(2, Date.valueOf(bit));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                row.add(rs.getString("Ad") + " " + rs.getString("Soyad"));
                row.add(rs.getString("KitapAdi"));
                row.add(rs.getString("OduncTarihi"));
                row.add(rs.getString("SonTeslimTarihi"));
                String teslim = rs.getString("TeslimTarihi");
                row.add(teslim != null ? teslim : "-");
                row.add(teslim != null ? "Teslim Edildi" : "Ödünçte");
                table.getItems().add(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * süresi geçmiş ve hala teslim edilmemiş kitapları listeler,
     * gecikme gününü hesaplayarak rapor tablosuna yazar .
     * 
     * @param table
     */
    private void gecikenRaporu(TableView<ObservableList<String>> table) {
        String[] kolonlar = { "Üye", "Kitap", "Ödünç Tarihi", "Son Teslim", "Gecikme (Gün)" };
        for (int i = 0; i < kolonlar.length; i++) {
            final int idx = i;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(kolonlar[i]);
            col.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get(idx)));
            col.setMinWidth(120);
            table.getColumns().add(col);
        }
        // ODUNC tablosu ile UYE VE KITAP tablolarını joinleyerek raporu oluşturur,
        // TeslimTarihi NULL ise henüz teslim edilmemiştir,
        // ve SonTeslmiTarihi ile CURDATE() karşılaştırılarak gecikme günü hesaplanır
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT u.Ad, u.Soyad, k.KitapAdi, o.OduncTarihi, o.SonTeslimTarihi, " +
                    "DATEDIFF(CURDATE(), o.SonTeslimTarihi) AS GecikmeGunu " +
                    "FROM ODUNC o " +
                    "JOIN UYE u ON o.UyeID = u.UyeID " +
                    "JOIN KITAP k ON o.KitapID = k.KitapID " +
                    "WHERE o.TeslimTarihi IS NULL AND o.SonTeslimTarihi < CURDATE() " +
                    "ORDER BY GecikmeGunu DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                row.add(rs.getString("Ad") + " " + rs.getString("Soyad"));
                row.add(rs.getString("KitapAdi"));
                row.add(rs.getString("OduncTarihi"));
                row.add(rs.getString("SonTeslimTarihi"));
                row.add(String.valueOf(rs.getInt("GecikmeGunu")));
                table.getItems().add(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * belirlenen tarih aralığında en çok ödünç alınan kitapları listeler,
     * her kitap için toplam ödünç sayısını hesaplar
     * 
     * @param table
     * @param bas
     * @param bit
     */
    private void enCokOduncRaporu(TableView<ObservableList<String>> table, LocalDate bas, LocalDate bit) {
        String[] kolonlar = { "Kitap Adı", "Yazar", "Ödünç Sayısı" };
        for (int i = 0; i < kolonlar.length; i++) {
            final int idx = i;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(kolonlar[i]);
            col.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get(idx)));
            col.setMinWidth(150);
            table.getColumns().add(col);
        }

        // ODUNC tablosu ile KITAP tablolarını joinleyerek raporu oluşturur,
        // parametre olarak gelen tarih aralığını kullanır,
        // her kitap için COUNT ile toplam ödünç sayısını hesaplar
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT k.KitapAdi, k.Yazar, COUNT(*) AS OduncSayisi " +
                    "FROM ODUNC o " +
                    "JOIN KITAP k ON o.KitapID = k.KitapID " +
                    "WHERE o.OduncTarihi BETWEEN ? AND ? " +
                    "GROUP BY k.KitapID, k.KitapAdi, k.Yazar " +
                    "ORDER BY OduncSayisi DESC";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(bas));
            stmt.setDate(2, Date.valueOf(bit));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                row.add(rs.getString("KitapAdi"));
                row.add(rs.getString("Yazar"));
                row.add(String.valueOf(rs.getInt("OduncSayisi")));
                table.getItems().add(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * tüm üyeler için özet rapor oluşturur,
     * her üyenin toplam ödünç, aktif ödünç ve ceza bilgilerini getirir .
     * 
     * @param table
     */
    private void uyeOzetRaporu(TableView<ObservableList<String>> table) {
        String[] kolonlar = { "ID", "Ad", "Soyad", "Toplam Ödünç", "Aktif Ödünç", "Toplam Ceza" };
        for (int i = 0; i < kolonlar.length; i++) {
            final int idx = i;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(kolonlar[i]);
            col.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get(idx)));
            col.setMinWidth(100);
            table.getColumns().add(col);
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT UyeID FROM UYE";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                int uyeId = rs.getInt("UyeID");

                // her üye için bu sorgu işlevini sp_UyeOzetRapor procedure ile işler,
                CallableStatement cstmt = conn.prepareCall("{CALL sp_UyeOzetRapor(?)}");
                cstmt.setInt(1, uyeId);
                ResultSet spRs = cstmt.executeQuery();

                if (spRs.next()) {
                    ObservableList<String> row = FXCollections.observableArrayList();
                    row.add(String.valueOf(spRs.getInt("UyeID")));
                    row.add(spRs.getString("Ad"));
                    row.add(spRs.getString("Soyad"));
                    row.add(String.valueOf(spRs.getInt("ToplamOdunc")));
                    row.add(String.valueOf(spRs.getInt("AktifOdunc")));
                    row.add(String.valueOf(spRs.getDouble("ToplamCeza")));
                    table.getItems().add(row);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * sistem de en aktif olan üyeleri listeler,
     * sıralamayı üyelerin toplam ödünç sayısına göre yapar .
     * 
     * @param table
     */
    private void enAktifUyeler(TableView<ObservableList<String>> table) {
        String[] kolonlar = { "Üye", "Toplam Ödünç Sayısı" };
        for (int i = 0; i < kolonlar.length; i++) {
            final int idx = i;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(kolonlar[i]);
            col.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get(idx)));
            col.setMinWidth(150);
            table.getColumns().add(col);
        }

        // UYE tablosu ile ODUNC tablolarını joinleyerek raporu oluşturur,
        // eşleşen UyeID değerlerine göre ,
        // her üye için COUNT ile toplam ödünç sayısını hesaplar
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT u.Ad, u.Soyad, COUNT(o.OduncID) AS OduncSayisi " +
                    "FROM UYE u " +
                    "LEFT JOIN ODUNC o ON u.UyeID = o.UyeID " +
                    "GROUP BY u.UyeID, u.Ad, u.Soyad " +
                    "ORDER BY OduncSayisi DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                row.add(rs.getString("Ad") + " " + rs.getString("Soyad"));
                row.add(String.valueOf(rs.getInt("OduncSayisi")));
                table.getItems().add(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * en çok ceza alan üyeleri listeler,
     * ceza sayısı ve toplam cea tutarını raporlar,
     * sıralama toplam cezaya göre gerçekleştirilir .
     * 
     * @param table
     */
    private void enCokCezaAlanlar(TableView<ObservableList<String>> table) {
        String[] kolonlar = { "Üye", "Ceza Sayısı", "Toplam Ceza (TL)" };
        for (int i = 0; i < kolonlar.length; i++) {
            final int idx = i;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(kolonlar[i]);
            col.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get(idx)));
            col.setMinWidth(150);
            table.getColumns().add(col);
        }

        // UYE tablosu ile CEZA tablolarını joinleyerek raporu oluşturur,
        // eşleşen UyeID değerlerine göre ,
        // her üye için COUNT ile toplam ceza sayısını ve SUM ile toplam ceza tutarını
        // hesaplar
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT u.Ad, u.Soyad, COUNT(c.CezaID) AS CezaSayisi, SUM(c.Tutar) AS ToplamCeza " +
                    "FROM UYE u " +
                    "LEFT JOIN CEZA c ON u.UyeID = c.UyeID " +
                    "GROUP BY u.UyeID, u.Ad, u.Soyad " +
                    "HAVING CezaSayisi > 0 " +
                    "ORDER BY ToplamCeza DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                row.add(rs.getString("Ad") + " " + rs.getString("Soyad"));
                row.add(String.valueOf(rs.getInt("CezaSayisi")));
                row.add(String.format("%.2f", rs.getDouble("ToplamCeza")));
                table.getItems().add(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}