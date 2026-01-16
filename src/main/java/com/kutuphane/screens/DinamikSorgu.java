package com.kutuphane.screens;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.kutuphane.db.DatabaseConnection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DinamikSorgu {
    private Stage stage;
    private int kullaniciId;

    public DinamikSorgu(Stage stage, int kullaniciId) {
        this.stage = stage;
        this.kullaniciId = kullaniciId;
    }

    public Scene getScene() {
        Label title = new Label("Dinamik Kitap Arama");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // =================== tableview ===================

        TextField kitapAdiField = new TextField();
        kitapAdiField.setPromptText("Kitap Adı");

        TextField yazarField = new TextField();
        yazarField.setPromptText("Yazar");

        ComboBox<String> kategoriCombo = new ComboBox<>();
        kategoriCombo.setPromptText("Kategori");
        kategoriCombo.getItems().add("");
        loadKategoriler(kategoriCombo);

        TextField minYilField = new TextField();
        minYilField.setPromptText("Min Yıl");
        minYilField.setPrefWidth(80);

        TextField maxYilField = new TextField();
        maxYilField.setPromptText("Max Yıl");
        maxYilField.setPrefWidth(80);

        CheckBox mevcutCheck = new CheckBox("Sadece Mevcut Kitaplar");

        // sıralama seçenekleri

        Label siralamaLabel = new Label("Sıralama:");
        ComboBox<String> siralamaCombo = new ComboBox<>();
        siralamaCombo.getItems().addAll("KitapAdi", "Yazar", "BasimYili", "MevcutAdet");
        siralamaCombo.setValue("KitapAdi");

        ComboBox<String> siralamaYonCombo = new ComboBox<>();
        siralamaYonCombo.getItems().addAll("Artan (A-Z)", "Azalan (Z-A)");
        siralamaYonCombo.setValue("Artan (A-Z)");

        Button araBtn = new Button("Ara");
        araBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button temizleBtn = new Button("Temizle");

        Button geriBtn = new Button("Geri");

        Button excelBtn = new Button("Excel");
        excelBtn.setStyle("-fx-background-color: #217346; -fx-text-fill: white;");

        Button pdfBtn = new Button("PDF");
        pdfBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");

        // sonuç tablosu
        TableView<ObservableList<String>> table = new TableView<>();

        // dinamik oluşturulan SQL in gösterimi
        Label sqlLabel = new Label("Oluşturulan SQL:");
        TextArea sqlArea = new TextArea();
        sqlArea.setEditable(false);
        sqlArea.setPrefHeight(60);

        Label mesaj = new Label();

        // =================== handlers ===================

        araBtn.setOnAction(e -> {
            table.getColumns().clear();
            table.getItems().clear();

            // dinamik sql oluşturur
            StringBuilder sql = new StringBuilder();
            sql.append(
                    "SELECT k.KitapID, k.KitapAdi, k.Yazar, kat.KategoriAdi, k.Yayinevi, k.BasimYili, k.ToplamAdet, k.MevcutAdet ");
            sql.append("FROM KITAP k LEFT JOIN KATEGORI kat ON k.KategoriID = kat.KategoriID WHERE 1=1");

            if (!kitapAdiField.getText().isEmpty()) {
                sql.append(" AND k.KitapAdi LIKE '%").append(kitapAdiField.getText()).append("%'");
            }

            if (!yazarField.getText().isEmpty()) {
                sql.append(" AND k.Yazar LIKE '%").append(yazarField.getText()).append("%'");
            }

            if (kategoriCombo.getValue() != null && !kategoriCombo.getValue().isEmpty()) {
                sql.append(" AND kat.KategoriAdi = '").append(kategoriCombo.getValue()).append("'");
            }

            if (!minYilField.getText().isEmpty()) {
                sql.append(" AND k.BasimYili >= ").append(minYilField.getText());
            }

            if (!maxYilField.getText().isEmpty()) {
                sql.append(" AND k.BasimYili <= ").append(maxYilField.getText());
            }

            if (mevcutCheck.isSelected()) {
                sql.append(" AND k.MevcutAdet > 0");
            }

            // sıralama ekler
            String siralamaKolon = siralamaCombo.getValue();
            String siralamaYon = siralamaYonCombo.getValue().equals("Artan (A-Z)") ? "ASC" : "DESC";
            sql.append(" ORDER BY k." + siralamaKolon + " " + siralamaYon);

            sqlArea.setText(sql.toString());

            // tablo kolonlarını ekler
            String[] kolonlar = { "ID", "Kitap Adı", "Yazar", "Kategori", "Yayınevi", "Yıl", "Toplam", "Mevcut" };
            for (int i = 0; i < kolonlar.length; i++) {
                final int idx = i;
                TableColumn<ObservableList<String>, String> col = new TableColumn<>(kolonlar[i]);
                col.setCellValueFactory(
                        data -> new javafx.beans.property.SimpleStringProperty(data.getValue().get(idx)));
                col.setMinWidth(80);
                table.getColumns().add(col);
            }

            // database bağlantısı yapar, verileri getirir ,tabloya ekler
            try (Connection conn = DatabaseConnection.getConnection()) {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql.toString());

                int count = 0;
                while (rs.next()) {
                    ObservableList<String> row = FXCollections.observableArrayList();
                    row.add(String.valueOf(rs.getInt("KitapID")));
                    row.add(rs.getString("KitapAdi"));
                    row.add(rs.getString("Yazar"));
                    row.add(rs.getString("KategoriAdi"));
                    row.add(rs.getString("Yayinevi"));
                    row.add(String.valueOf(rs.getInt("BasimYili")));
                    row.add(String.valueOf(rs.getInt("ToplamAdet")));
                    row.add(String.valueOf(rs.getInt("MevcutAdet")));
                    table.getItems().add(row);
                    count++;
                }
                mesaj.setText(count + " kayıt bulundu.");
                mesaj.setStyle("-fx-text-fill: green;");

            } catch (SQLException ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        temizleBtn.setOnAction(e -> {
            kitapAdiField.clear();
            yazarField.clear();
            kategoriCombo.setValue(null);
            minYilField.clear();
            maxYilField.clear();
            mevcutCheck.setSelected(false);
            table.getColumns().clear();
            table.getItems().clear();
            sqlArea.clear();
            mesaj.setText("");
        });

        geriBtn.setOnAction(e -> {
            MainMenu menu = new MainMenu(stage, kullaniciId, "", "");
            stage.setScene(menu.getScene());
        });

        excelBtn.setOnAction(e -> {
            if (table.getItems().isEmpty()) {
                mesaj.setText("Önce arama yapın!");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }

            try {
                org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
                org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("Kitaplar");

                org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(0);
                String[] kolonlar = { "ID", "Kitap Adı", "Yazar", "Kategori", "Yayınevi", "Yıl", "Toplam", "Mevcut" };
                for (int i = 0; i < kolonlar.length; i++) {
                    headerRow.createCell(i).setCellValue(kolonlar[i]);
                }

                int rowNum = 1;
                for (ObservableList<String> rowData : table.getItems()) {
                    org.apache.poi.xssf.usermodel.XSSFRow row = sheet.createRow(rowNum++);
                    for (int i = 0; i < rowData.size(); i++) {
                        row.createCell(i).setCellValue(rowData.get(i));
                    }
                }

                javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
                fileChooser.setTitle("Excel Kaydet");
                fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Excel", "*.xlsx"));
                fileChooser.setInitialFileName("kitaplar.xlsx");
                java.io.File file = fileChooser.showSaveDialog(stage);

                if (file != null) {
                    java.io.FileOutputStream out = new java.io.FileOutputStream(file);
                    workbook.write(out);
                    out.close();
                    workbook.close();
                    mesaj.setText("Excel kaydedildi: " + file.getName());
                    mesaj.setStyle("-fx-text-fill: green;");
                }
            } catch (Exception ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        // PDF export
        pdfBtn.setOnAction(e -> {
            if (table.getItems().isEmpty()) {
                mesaj.setText("Önce arama yapın!");
                mesaj.setStyle("-fx-text-fill: red;");
                return;
            }

            try {
                javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
                fileChooser.setTitle("PDF Kaydet");
                fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
                fileChooser.setInitialFileName("kitaplar.pdf");
                java.io.File file = fileChooser.showSaveDialog(stage);

                if (file != null) {
                    com.itextpdf.text.Document document = new com.itextpdf.text.Document();
                    com.itextpdf.text.pdf.PdfWriter.getInstance(document, new java.io.FileOutputStream(file));
                    document.open();

                    // Başlık
                    com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD);
                    document.add(new com.itextpdf.text.Paragraph("Kitap Listesi", titleFont));
                    document.add(new com.itextpdf.text.Paragraph(" "));

                    // Tablo
                    com.itextpdf.text.pdf.PdfPTable pdfTable = new com.itextpdf.text.pdf.PdfPTable(8);
                    pdfTable.setWidthPercentage(100);

                    // Başlık satırı
                    String[] kolonlar = { "ID", "Kitap Adi", "Yazar", "Kategori", "Yayinevi", "Yil", "Toplam",
                            "Mevcut" };
                    for (String kolon : kolonlar) {
                        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(
                                new com.itextpdf.text.Phrase(kolon));
                        cell.setBackgroundColor(com.itextpdf.text.BaseColor.LIGHT_GRAY);
                        pdfTable.addCell(cell);
                    }

                    // Veri satırları
                    for (ObservableList<String> rowData : table.getItems()) {
                        for (String data : rowData) {
                            pdfTable.addCell(data != null ? data : "");
                        }
                    }

                    document.add(pdfTable);
                    document.close();

                    mesaj.setText("PDF kaydedildi: " + file.getName());
                    mesaj.setStyle("-fx-text-fill: green;");
                }
            } catch (Exception ex) {
                mesaj.setText("Hata: " + ex.getMessage());
                mesaj.setStyle("-fx-text-fill: red;");
            }
        });

        // =================== layout ===================

        HBox filterBox1 = new HBox(10, new Label("Kitap Adı:"), kitapAdiField, new Label("Yazar:"), yazarField,
                new Label("Kategori:"), kategoriCombo);
        HBox filterBox2 = new HBox(10, new Label("Basım Yılı:"), minYilField, new Label("-"), maxYilField, mevcutCheck);
        HBox filterBox3 = new HBox(10, siralamaLabel, siralamaCombo, siralamaYonCombo);
        HBox btnBox = new HBox(10, araBtn, temizleBtn, excelBtn, pdfBtn, geriBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(title, filterBox1, filterBox2, filterBox3, btnBox, table, sqlLabel, sqlArea, mesaj);
        return new Scene(root, 1000, 650);
    }

    /*
     * KATEGORI tablosundan kategorileri yükler,
     * ComboBox'a ekler,
     * 
     * @return void
     */
    private void loadKategoriler(ComboBox<String> combo) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT KategoriAdi FROM KATEGORI";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                combo.getItems().add(rs.getString("KategoriAdi"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}