-- =============================================
-- KÜTÜPHANE YÖNETİM SİSTEMİ VERİTABANI SCRIPTİ
-- =============================================

-- Veritabanını oluştur
DROP DATABASE IF EXISTS kutuphane;
CREATE DATABASE kutuphane;
USE kutuphane;

-- =============================================
-- TABLOLAR
-- =============================================

-- Kullanıcı tablosu (Admin/Görevli)
CREATE TABLE KULLANICI (
    KullaniciID INT AUTO_INCREMENT PRIMARY KEY,
    KullaniciAdi VARCHAR(50) NOT NULL UNIQUE,
    Sifre VARCHAR(100) NOT NULL,
    Rol ENUM('Admin', 'Gorevli') NOT NULL DEFAULT 'Gorevli'
);

-- Kategori tablosu
CREATE TABLE KATEGORI (
    KategoriID INT AUTO_INCREMENT PRIMARY KEY,
    KategoriAdi VARCHAR(50) NOT NULL UNIQUE
);

-- Üye tablosu
CREATE TABLE UYE (
    UyeID INT AUTO_INCREMENT PRIMARY KEY,
    Ad VARCHAR(50) NOT NULL,
    Soyad VARCHAR(50) NOT NULL,
    Telefon VARCHAR(15),
    Email VARCHAR(100) UNIQUE,
    ToplamBorc DECIMAL(10,2) DEFAULT 0.00
);

-- Kitap tablosu
CREATE TABLE KITAP (
    KitapID INT AUTO_INCREMENT PRIMARY KEY,
    KitapAdi VARCHAR(150) NOT NULL,
    Yazar VARCHAR(100) NOT NULL,
    KategoriID INT,
    Yayinevi VARCHAR(100),
    BasimYili INT,
    ToplamAdet INT NOT NULL DEFAULT 1,
    MevcutAdet INT NOT NULL DEFAULT 1,
    FOREIGN KEY (KategoriID) REFERENCES KATEGORI(KategoriID)
);

-- Ödünç tablosu
CREATE TABLE ODUNC (
    OduncID INT AUTO_INCREMENT PRIMARY KEY,
    UyeID INT NOT NULL,
    KitapID INT NOT NULL,
    KullaniciID INT NOT NULL,
    OduncTarihi DATE NOT NULL,
    SonTeslimTarihi DATE NOT NULL,
    TeslimTarihi DATE DEFAULT NULL,
    FOREIGN KEY (UyeID) REFERENCES UYE(UyeID),
    FOREIGN KEY (KitapID) REFERENCES KITAP(KitapID),
    FOREIGN KEY (KullaniciID) REFERENCES KULLANICI(KullaniciID)
);

-- Ceza tablosu
CREATE TABLE CEZA (
    CezaID INT AUTO_INCREMENT PRIMARY KEY,
    OduncID INT NOT NULL,
    UyeID INT NOT NULL,
    GecikmeGunu INT NOT NULL,
    Tutar DECIMAL(10,2) NOT NULL,
    OlusturmaTarihi DATE NOT NULL,
    FOREIGN KEY (OduncID) REFERENCES ODUNC(OduncID),
    FOREIGN KEY (UyeID) REFERENCES UYE(UyeID)
);

-- Log tablosu
CREATE TABLE LOG_ISLEM (
    LogID INT AUTO_INCREMENT PRIMARY KEY,
    TabloAdi VARCHAR(50) NOT NULL,
    IslemTipi VARCHAR(20) NOT NULL,
    Aciklama VARCHAR(255),
    IslemZamani DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- STORED PROCEDURES
-- =============================================

-- SP 1: Yeni Ödünç Ver
DELIMITER //
CREATE PROCEDURE sp_YeniOduncVer(
    IN p_UyeID INT,
    IN p_KitapID INT,
    IN p_KullaniciID INT
)
BEGIN
    DECLARE aktifOdunc INT;
    DECLARE mevcutStok INT;
    DECLARE gecikmisSayisi INT;
    DECLARE uyeBorc DECIMAL(10,2);
    
    -- 1. Kitap stokta var mı?
    SELECT MevcutAdet INTO mevcutStok 
    FROM KITAP 
    WHERE KitapID = p_KitapID;
    
    IF mevcutStok <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Kitap stokta yok!';
    END IF;
    
    -- 2. Üyenin aktif ödünç sayısını kontrol et (max 5)
    SELECT COUNT(*) INTO aktifOdunc 
    FROM ODUNC 
    WHERE UyeID = p_UyeID AND TeslimTarihi IS NULL;
    
    IF aktifOdunc >= 5 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Üye en fazla 5 kitap ödünç alabilir!';
    END IF;
    
    -- 3. Gecikmiş kitabı var mı?
    SELECT COUNT(*) INTO gecikmisSayisi
    FROM ODUNC
    WHERE UyeID = p_UyeID 
      AND TeslimTarihi IS NULL 
      AND SonTeslimTarihi < CURDATE();
    
    IF gecikmisSayisi > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Gecikmiş kitabı olan üyeye yeni kitap verilemez!';
    END IF;
    
    -- 4. Borcu var mı?
    SELECT ToplamBorc INTO uyeBorc
    FROM UYE
    WHERE UyeID = p_UyeID;
    
    IF uyeBorc > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Borcu olan üyeye yeni kitap verilemez!';
    END IF;
    
    -- 5. Tüm kontroller başarılı, ödünç kaydı oluştur
    INSERT INTO ODUNC (UyeID, KitapID, KullaniciID, OduncTarihi, SonTeslimTarihi)
    VALUES (p_UyeID, p_KitapID, p_KullaniciID, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 15 DAY));
    
END //
DELIMITER ;

-- SP 2: Kitap Teslim Al
DELIMITER //
CREATE PROCEDURE sp_KitapTeslimAl(
    IN p_OduncID INT,
    IN p_TeslimTarihi DATE
)
BEGIN
    DECLARE v_SonTeslimTarihi DATE;
    DECLARE v_UyeID INT;
    DECLARE v_GecikmeGunu INT;
    DECLARE v_CezaTutar DECIMAL(10,2);
    
    -- Ödünç bilgilerini al
    SELECT SonTeslimTarihi, UyeID INTO v_SonTeslimTarihi, v_UyeID
    FROM ODUNC
    WHERE OduncID = p_OduncID;
    
    -- TeslimTarihi güncelle
    UPDATE ODUNC
    SET TeslimTarihi = p_TeslimTarihi
    WHERE OduncID = p_OduncID;
    
    -- Gecikme kontrolü
    IF p_TeslimTarihi > v_SonTeslimTarihi THEN
        SET v_GecikmeGunu = DATEDIFF(p_TeslimTarihi, v_SonTeslimTarihi);
        SET v_CezaTutar = v_GecikmeGunu * 5.00;
        
        INSERT INTO CEZA (OduncID, UyeID, GecikmeGunu, Tutar, OlusturmaTarihi)
        VALUES (p_OduncID, v_UyeID, v_GecikmeGunu, v_CezaTutar, p_TeslimTarihi);
    END IF;
    
END //
DELIMITER ;

-- SP 3: Üye Özet Rapor
DELIMITER //
CREATE PROCEDURE sp_UyeOzetRapor(
    IN p_UyeID INT
)
BEGIN
    SELECT 
        u.UyeID,
        u.Ad,
        u.Soyad,
        (SELECT COUNT(*) FROM ODUNC WHERE UyeID = p_UyeID) AS ToplamOdunc,
        (SELECT COUNT(*) FROM ODUNC WHERE UyeID = p_UyeID AND TeslimTarihi IS NULL) AS AktifOdunc,
        (SELECT COALESCE(SUM(Tutar), 0) FROM CEZA WHERE UyeID = p_UyeID) AS ToplamCeza
    FROM UYE u
    WHERE u.UyeID = p_UyeID;
END //
DELIMITER ;

-- =============================================
-- TRIGGERS
-- =============================================

-- Trigger 1: Ödünç verildiğinde stok azalt ve log yaz
DELIMITER //
CREATE TRIGGER TR_ODUNC_INSERT
AFTER INSERT ON ODUNC
FOR EACH ROW
BEGIN
    UPDATE KITAP 
    SET MevcutAdet = MevcutAdet - 1 
    WHERE KitapID = NEW.KitapID;
    
    INSERT INTO LOG_ISLEM (TabloAdi, IslemTipi, Aciklama)
    VALUES ('ODUNC', 'INSERT', CONCAT('Üye ', NEW.UyeID, ' kitap ', NEW.KitapID, ' ödünç aldı'));
END //
DELIMITER ;

-- Trigger 2: Kitap iade edildiğinde stok artır ve log yaz
DELIMITER //
CREATE TRIGGER TR_ODUNC_UPDATE_TESLIM
AFTER UPDATE ON ODUNC
FOR EACH ROW
BEGIN
    IF OLD.TeslimTarihi IS NULL AND NEW.TeslimTarihi IS NOT NULL THEN
        UPDATE KITAP 
        SET MevcutAdet = MevcutAdet + 1 
        WHERE KitapID = NEW.KitapID;
        
        INSERT INTO LOG_ISLEM (TabloAdi, IslemTipi, Aciklama)
        VALUES ('ODUNC', 'UPDATE', CONCAT('Kitap ', NEW.KitapID, ' iade edildi'));
    END IF;
END //
DELIMITER ;

-- Trigger 3: Ceza eklendiğinde üyenin borcunu güncelle ve log yaz
DELIMITER //
CREATE TRIGGER TR_CEZA_INSERT
AFTER INSERT ON CEZA
FOR EACH ROW
BEGIN
    UPDATE UYE 
    SET ToplamBorc = ToplamBorc + NEW.Tutar 
    WHERE UyeID = NEW.UyeID;
    
    INSERT INTO LOG_ISLEM (TabloAdi, IslemTipi, Aciklama)
    VALUES ('CEZA', 'INSERT', CONCAT('Üye ', NEW.UyeID, ' için ', NEW.Tutar, ' TL ceza eklendi'));
END //
DELIMITER ;

-- Trigger 4: Borcu veya aktif ödüncü olan üye silinemez
DELIMITER //
CREATE TRIGGER TR_UYE_DELETE_BLOCK
BEFORE DELETE ON UYE
FOR EACH ROW
BEGIN
    DECLARE aktifOdunc INT;
    
    SELECT COUNT(*) INTO aktifOdunc 
    FROM ODUNC 
    WHERE UyeID = OLD.UyeID AND TeslimTarihi IS NULL;
    
    IF aktifOdunc > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Aktif ödüncü olan üye silinemez!';
    END IF;
    
    IF OLD.ToplamBorc > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Borcu olan üye silinemez!';
    END IF;
END //
DELIMITER ;

-- =============================================
-- ÖRNEK VERİLER
-- =============================================

-- Kullanıcılar
INSERT INTO KULLANICI (KullaniciAdi, Sifre, Rol) VALUES
('admin', '1234', 'Admin'),
('gorevli1', '1234', 'Gorevli');

-- Kategoriler
INSERT INTO KATEGORI (KategoriAdi) VALUES
('Roman'),
('Bilim'),
('Tarih'),
('Felsefe'),
('Bilgisayar');

-- Üyeler
INSERT INTO UYE (Ad, Soyad, Telefon, Email) VALUES
('Furkan', 'Leylek', '5551234567', 'ahmet@mail.com'),
('Zeynep', 'Kaya', '5559876543', 'zeynep@mail.com'),
('Mehmet', 'Demir', '5554567890', 'mehmet@mail.com');

-- Kitaplar
INSERT INTO KITAP (KitapAdi, Yazar, KategoriID, Yayinevi, BasimYili, ToplamAdet, MevcutAdet) VALUES
('Suç ve Ceza', 'Dostoyevski', 1, 'İş Bankası', 2020, 3, 3),
('Cosmos', 'Carl Sagan', 2, 'Altın Kitaplar', 2019, 2, 2),
('Sapiens', 'Yuval Noah Harari', 3, 'Kolektif', 2021, 4, 4),
('Tutunamayanlar', 'Oğuz Atay', 1, 'İletişim Yayınları', 1971, 2, 2);

-- =============================================
-- KURULUM TAMAMLANDI
-- =============================================
SELECT 'Veritabanı başarıyla kuruldu!' AS Mesaj;