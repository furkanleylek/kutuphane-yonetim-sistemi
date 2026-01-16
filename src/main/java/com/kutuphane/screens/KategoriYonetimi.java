package com.kutuphane.screens;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.kutuphane.db.DatabaseConnection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class KategoriYonetimi {
    private final Stage stage;
    private final int kullaniciId;
    private TableView<KategoriItem> table;
    private ObservableList<KategoriItem> kategoriListesi;

    public KategoriYonetimi(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
        this.kategoriListesi = FXCollections.observableArrayList();
    }

    public Scene getScene() {
        Label title = new Label("Kategori Yönetimi");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // =================== tableview ===================

        table = new TableView<>();

        TableColumn<KategoriItem, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("kategoriId"));

        TableColumn<KategoriItem, String> adCol = new TableColumn<>("Kategori Adı");
        adCol.setCellValueFactory(new PropertyValueFactory<>("kategoriAdi"));
        adCol.setMinWidth(200);

        TableColumn<KategoriItem, Integer> kitapSayisiCol = new TableColumn<>("Kitap Sayısı");
        kitapSayisiCol.setCellValueFactory(new PropertyValueFactory<>("kitapSayisi"));

        table.getColumns().addAll(idCol, adCol, kitapSayisiCol);
        table.setItems(kategoriListesi);

        TextField kategoriField = new TextField();
        kategoriField.setPromptText("Kategori Adı");

        Button ekleBtn = new Button("Ekle");
        Button silBtn = new Button("Sil");
        Button geriBtn = new Button("Geri");

        Label mesaj = new Label();

        // tablodan satıra tıklandığında kategori adını input alanına alır
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                kategoriField.setText(newVal.getKategoriAdi());
            }
        });

        // =================== handlers ===================

        // yeni kategori ekler
        ekleBtn.setOnAction(e -> {
            if (kategoriField.getText().isEmpty()) {
                mesaj.setText("Kategori adı boş olamaz !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO KATEGORI (KategoriAdi) VALUES (?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, kategoriField.getText());
                stmt.executeUpdate();
                mesaj.setText("Kategori eklendi !");
                mesaj.setStyle("-fx-text-fill: green;");
                loadKategoriler();
                kategoriField.clear();
            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        silBtn.setOnAction(e -> {
            KategoriItem selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                mesaj.setText("Lütfen bir kategori seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "DELETE FROM KATEGORI WHERE KategoriID = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selected.getKategoriId());
                stmt.executeUpdate();
                mesaj.setText("Kategori silindi !");
                mesaj.setStyle("-fx-text-fill: green;");
                loadKategoriler();
                kategoriField.clear();
            } catch (SQLException ex) {
                mesaj.setText("Hata: Bu kategoride kitap var, silinemiyor !");
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        loadKategoriler();

        // =================== layout ===================

        HBox formBox = new HBox(10, kategoriField, ekleBtn, silBtn, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, table, formBox, mesaj);

        return new Scene(root, 500, 400);
    }

    /**
     * KATEGORI tablosundan kategorileri yükler,
     * KATEGORI tablosunu KITAP tablosu ile eşleştirerek her kategori için kitap
     * sayısını bulur.
     */
    private void loadKategoriler() {
        kategoriListesi.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT k.KategoriID, k.KategoriAdi, COUNT(kt.KitapID) AS KitapSayisi " +
                    "FROM KATEGORI k LEFT JOIN KITAP kt ON k.KategoriID = kt.KategoriID " +
                    "GROUP BY k.KategoriID, k.KategoriAdi";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                kategoriListesi.add(new KategoriItem(
                        rs.getInt("KategoriID"),
                        rs.getString("KategoriAdi"),
                        rs.getInt("KitapSayisi")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // inner class KATEGORI Table içerisindeki Items değerlerini temsil etmek için,
    public static class KategoriItem {
        private final int kategoriId;
        private final String kategoriAdi;
        private final int kitapSayisi;

        public KategoriItem(int kategoriId, String kategoriAdi, int kitapSayisi) {
            this.kategoriId = kategoriId;
            this.kategoriAdi = kategoriAdi;
            this.kitapSayisi = kitapSayisi;
        }

        public int getKategoriId() {
            return kategoriId;
        }

        public String getKategoriAdi() {
            return kategoriAdi;
        }

        public int getKitapSayisi() {
            return kitapSayisi;
        }
    }
}