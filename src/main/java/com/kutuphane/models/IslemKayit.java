package com.kutuphane.models;

public class IslemKayit {
    private final int logId;
    private final String islemTipi;
    private final String islemTuru;
    private final String aciklama;
    private final String islemZamani;

    public IslemKayit(int logId, String islemTipi, String islemTuru, String aciklama, String islemZamani) {
        this.logId = logId;
        this.islemTipi = islemTipi;
        this.islemTuru = islemTuru;
        this.aciklama = aciklama;
        this.islemZamani = islemZamani;
    }

    public int getLogId() {
        return logId;
    }

    public String getIslemTipi() {
        return islemTipi;
    }

    public String getIslemTuru() {
        return islemTuru;
    }

    public String getAciklama() {
        return aciklama;
    }

    public String getIslemZamani() {
        return islemZamani;
    }
}