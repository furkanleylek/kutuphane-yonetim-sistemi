package com.kutuphane.screens;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.kutuphane.db.DatabaseConnection;
import com.kutuphane.models.Kitap;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class KitapYonetimi {
    private Stage stage;
    private int kullaniciId;
    private TableView<Kitap> table;
    private ObservableList<Kitap> kitapListesi;
    private ComboBox<String> kategoriCombo;

    public KitapYonetimi(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
        this.kitapListesi = FXCollections.observableArrayList();
    }

    public Scene getScene() {
        Label title = new Label("Kitap Yönetimi");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // =================== tableview ===================

        table = new TableView<>();

        TableColumn<Kitap, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("kitapId"));

        TableColumn<Kitap, String> adCol = new TableColumn<>("Kitap Adı");
        adCol.setCellValueFactory(new PropertyValueFactory<>("kitapAdi"));
        adCol.setMinWidth(150);

        TableColumn<Kitap, String> yazarCol = new TableColumn<>("Yazar");
        yazarCol.setCellValueFactory(new PropertyValueFactory<>("yazar"));

        TableColumn<Kitap, String> kategoriCol = new TableColumn<>("Kategori");
        kategoriCol.setCellValueFactory(new PropertyValueFactory<>("kategoriAdi"));

        TableColumn<Kitap, String> yayinCol = new TableColumn<>("Yayınevi");
        yayinCol.setCellValueFactory(new PropertyValueFactory<>("yayinevi"));

        TableColumn<Kitap, Integer> yilCol = new TableColumn<>("Yıl");
        yilCol.setCellValueFactory(new PropertyValueFactory<>("basimYili"));

        TableColumn<Kitap, Integer> toplamCol = new TableColumn<>("Toplam");
        toplamCol.setCellValueFactory(new PropertyValueFactory<>("toplamAdet"));

        TableColumn<Kitap, Integer> mevcutCol = new TableColumn<>("Mevcut");
        mevcutCol.setCellValueFactory(new PropertyValueFactory<>("mevcutAdet"));

        table.getColumns().addAll(idCol, adCol, yazarCol, kategoriCol, yayinCol, yilCol, toplamCol, mevcutCol);
        table.setItems(kitapListesi);

        // =================== tableview - form alanları ===================
        TextField adField = new TextField();
        adField.setPromptText("Kitap Adı");

        TextField yazarField = new TextField();
        yazarField.setPromptText("Yazar");

        kategoriCombo = new ComboBox<>();
        kategoriCombo.setPromptText("Kategori");
        loadKategoriler();

        TextField yayinField = new TextField();
        yayinField.setPromptText("Yayınevi");

        TextField yilField = new TextField();
        yilField.setPromptText("Yıl");

        TextField adetField = new TextField();
        adetField.setPromptText("Adet");

        // =================== tableview - butonlar ===================

        Button ekleBtn = new Button("Ekle");
        Button guncelleBtn = new Button("Güncelle");
        Button silBtn = new Button("Sil");
        Button geriBtn = new Button("Geri");

        Label mesaj = new Label();

        // tablodan bir satıra tıklanıldığında, satırla ilgili bilgileri form alanlarına
        // doldurur .

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                adField.setText(newVal.getKitapAdi());
                yazarField.setText(newVal.getYazar());
                kategoriCombo.setValue(newVal.getKategoriAdi());
                yayinField.setText(newVal.getYayinevi());
                yilField.setText(String.valueOf(newVal.getBasimYili()));
                adetField.setText(String.valueOf(newVal.getToplamAdet()));
            }
        });

        // =================== handlers ===================

        // yeni kitap ekler
        ekleBtn.setOnAction(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                int kategoriId = getKategoriId(kategoriCombo.getValue());
                int adet = Integer.parseInt(adetField.getText());

                String sql = "INSERT INTO KITAP (KitapAdi, Yazar, KategoriID, Yayinevi, BasimYili, ToplamAdet, MevcutAdet) VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, adField.getText());
                stmt.setString(2, yazarField.getText());
                stmt.setInt(3, kategoriId);
                stmt.setString(4, yayinField.getText());
                stmt.setInt(5, Integer.parseInt(yilField.getText()));
                stmt.setInt(6, adet);
                stmt.setInt(7, adet);
                stmt.executeUpdate();

                mesaj.setText("Kitap eklendi !");
                mesaj.setStyle("-fx-text-fill: green;");
                loadKitaplar();
                temizleForm(
                        new TextField[] { adField, yazarField, yayinField, yilField, adetField },
                        kategoriCombo);

            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        // kitapla ilgili güncelleme yapar
        guncelleBtn.setOnAction(e -> {
            Kitap selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                mesaj.setText("Lütfen bir kitap seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                int kategoriId = getKategoriId(kategoriCombo.getValue());

                String sql = "UPDATE KITAP SET KitapAdi=?, Yazar=?, KategoriID=?, Yayinevi=?, BasimYili=?, ToplamAdet=? WHERE KitapID=?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, adField.getText());
                stmt.setString(2, yazarField.getText());
                stmt.setInt(3, kategoriId);
                stmt.setString(4, yayinField.getText());
                stmt.setInt(5, Integer.parseInt(yilField.getText()));
                stmt.setInt(6, Integer.parseInt(adetField.getText()));
                stmt.setInt(7, selected.getKitapId());
                stmt.executeUpdate();

                mesaj.setText("Kitap güncellendi!");
                mesaj.setStyle("-fx-text-fill: green;");
                loadKitaplar();
            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        silBtn.setOnAction(e -> {
            Kitap selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                mesaj.setText("Lütfen bir kitap seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "DELETE FROM KITAP WHERE KitapID=?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selected.getKitapId());
                stmt.executeUpdate();

                mesaj.setText("Kitap silindi!");
                mesaj.setStyle("-fx-text-fill: green;");
                loadKitaplar();
                temizleForm(
                        new TextField[] { adField, yazarField, yayinField, yilField, adetField },
                        kategoriCombo);
            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        loadKitaplar();

        // =================== layout ===================

        HBox formBox1 = new HBox(10, adField, yazarField, kategoriCombo);
        HBox formBox2 = new HBox(10, yayinField, yilField, adetField);
        HBox btnBox = new HBox(10, ekleBtn, guncelleBtn, silBtn, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, table, formBox1, formBox2, btnBox, mesaj);

        return new Scene(root, 1000, 600);
    }

    /**
     * KITAP ve KATEGORI tablolarını birleştirerek,
     * eşleşen KategoriID değerlerine göre,
     * kitap listesini tabloya aktarır.
     */
    private void loadKitaplar() {
        kitapListesi.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT k.*, kat.KategoriAdi FROM KITAP k LEFT JOIN KATEGORI kat ON k.KategoriID = kat.KategoriID";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                kitapListesi.add(new Kitap(
                        rs.getInt("KitapID"),
                        rs.getString("KitapAdi"),
                        rs.getString("Yazar"),
                        rs.getInt("KategoriID"),
                        rs.getString("KategoriAdi"),
                        rs.getString("Yayinevi"),
                        rs.getInt("BasimYili"),
                        rs.getInt("ToplamAdet"),
                        rs.getInt("MevcutAdet")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * KATEGORI tablosundan kategorileri yükler,
     * ComboBox'a ekler.
     */
    private void loadKategoriler() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT KategoriAdi FROM KATEGORI";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                kategoriCombo.getItems().add(rs.getString("KategoriAdi"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * seçilen KategoriAdi değerine göre veritabanından KATEGORI tablosundan ilgili
     * KategoriID değerini alır,
     */
    private int getKategoriId(String kategoriAdi) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT KategoriID FROM KATEGORI WHERE KategoriAdi = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, kategoriAdi);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("KategoriID");
            }
        }
        return 0;
    }

    /**
     * Form alanlarını temizler
     * TextField'ları boşaltır,
     * ComboBox'ların seçimini sıfırlar.
     */
    private void temizleForm(TextField[] fields, ComboBox<?>... combos) {
        for (TextField f : fields) {
            f.setText("");
        }

        for (ComboBox<?> c : combos) {
            c.getSelectionModel().clearSelection();
        }
    }

}