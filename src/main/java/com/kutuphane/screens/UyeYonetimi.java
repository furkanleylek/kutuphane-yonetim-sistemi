package com.kutuphane.screens;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.kutuphane.db.DatabaseConnection;
import com.kutuphane.models.Uye;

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

public class UyeYonetimi {
    private Stage stage;
    private int kullaniciId;
    private TableView<Uye> table;
    private ObservableList<Uye> uyeListesi;

    public UyeYonetimi(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
        this.uyeListesi = FXCollections.observableArrayList();
    }

    public Scene getScene() {
        // Başlık
        Label title = new Label("Üye Yönetimi");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // =================== tableview ===================

        table = new TableView<>();

        TableColumn<Uye, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("uyeId"));

        TableColumn<Uye, String> adCol = new TableColumn<>("Ad");
        adCol.setCellValueFactory(new PropertyValueFactory<>("ad"));

        TableColumn<Uye, String> soyadCol = new TableColumn<>("Soyad");
        soyadCol.setCellValueFactory(new PropertyValueFactory<>("soyad"));

        TableColumn<Uye, String> telCol = new TableColumn<>("Telefon");
        telCol.setCellValueFactory(new PropertyValueFactory<>("telefon"));

        TableColumn<Uye, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Uye, Double> borcCol = new TableColumn<>("Borç");
        borcCol.setCellValueFactory(new PropertyValueFactory<>("toplamBorc"));

        table.getColumns().addAll(idCol, adCol, soyadCol, telCol, emailCol, borcCol);
        table.setItems(uyeListesi);

        // input alanları
        TextField adField = new TextField();
        adField.setPromptText("Ad");

        TextField soyadField = new TextField();
        soyadField.setPromptText("Soyad");

        TextField telField = new TextField();
        telField.setPromptText("Telefon");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        Button ekleBtn = new Button("Ekle");
        Button guncelleBtn = new Button("Güncelle");
        Button silBtn = new Button("Sil");
        Button geriBtn = new Button("Geri");

        Label mesaj = new Label();

        // seçilen üye ile ilgili satırları form alanlarına doldurur
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                adField.setText(newVal.getAd());
                soyadField.setText(newVal.getSoyad());
                telField.setText(newVal.getTelefon());
                emailField.setText(newVal.getEmail());
            }
        });

        // =================== handlers ===================

        // yeni üye ekler
        ekleBtn.setOnAction(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO UYE (Ad, Soyad, Telefon, Email) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, adField.getText());
                stmt.setString(2, soyadField.getText());
                stmt.setString(3, telField.getText());
                stmt.setString(4, emailField.getText());
                stmt.executeUpdate();
                mesaj.setText("Üye eklendi !");
                mesaj.setStyle("-fx-text-fill: green;");
                loadUyeler();
                temizleForm(adField, soyadField, telField, emailField);
            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        guncelleBtn.setOnAction(e -> {
            Uye selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                mesaj.setText("Lütfen bir üye seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE UYE SET Ad=?, Soyad=?, Telefon=?, Email=? WHERE UyeID=?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, adField.getText());
                stmt.setString(2, soyadField.getText());
                stmt.setString(3, telField.getText());
                stmt.setString(4, emailField.getText());
                stmt.setInt(5, selected.getUyeId());
                stmt.executeUpdate();
                mesaj.setText("Üye güncellendi !");
                mesaj.setStyle("-fx-text-fill: green;");
                loadUyeler();
            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        silBtn.setOnAction(e -> {
            Uye selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                mesaj.setText("Lütfen bir üye seçin !");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {

                // üyeyi silmeden önce, henüz teslim edilmeyen ödünç kitap kontrolü yapar,
                // TeslimTarihi NULL olan kayıt var ise hata verir
                String kontrolSql = "SELECT COUNT(*) FROM ODUNC WHERE UyeID = ? AND TeslimTarihi IS NULL";
                PreparedStatement kontrolStmt = conn.prepareStatement(kontrolSql);
                kontrolStmt.setInt(1, selected.getUyeId());
                ResultSet rs = kontrolStmt.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) {
                    mesaj.setText("Aktif ödüncü olan üye silinemez!");
                    mesaj.setStyle("-fx-text-fill: red;");
                    return;
                }

                // Borç kontrolü
                if (selected.getToplamBorc() > 0) {
                    mesaj.setText("Borcu olan üye silinemez!");
                    mesaj.setStyle("-fx-text-fill: red;");
                    return;
                }

                // Önce eski ödünç kayıtlarını sil (iade edilmişler)
                String oduncSil = "DELETE FROM ODUNC WHERE UyeID = ? AND TeslimTarihi IS NOT NULL";
                PreparedStatement oduncStmt = conn.prepareStatement(oduncSil);
                oduncStmt.setInt(1, selected.getUyeId());
                oduncStmt.executeUpdate();

                // Sonra üyeyi sil
                String sql = "DELETE FROM UYE WHERE UyeID = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selected.getUyeId());
                stmt.executeUpdate();

                mesaj.setText("Üye silindi!");
                mesaj.setStyle("-fx-text-fill: green;");
                loadUyeler();
                temizleForm(adField, soyadField, telField, emailField);
            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        loadUyeler();

        // =================== layout ===================

        HBox formBox = new HBox(10, adField, soyadField, telField, emailField);
        HBox btnBox = new HBox(10, ekleBtn, guncelleBtn, silBtn, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, table, formBox, btnBox, mesaj);

        return new Scene(root, 900, 600);
    }

    /**
     * UYE tablosundan üyeleri yükler,
     * uyeListesi'ne ekler,
     */
    private void loadUyeler() {
        uyeListesi.clear();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM UYE";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                uyeListesi.add(new Uye(
                        rs.getInt("UyeID"),
                        rs.getString("Ad"),
                        rs.getString("Soyad"),
                        rs.getString("Telefon"),
                        rs.getString("Email"),
                        rs.getDouble("ToplamBorc")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Form alanlarını temizler
     */
    private void temizleForm(TextField... fields) {
        for (TextField f : fields)
            f.setText("");
    }
}