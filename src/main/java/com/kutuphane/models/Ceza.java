package com.kutuphane.models;

public class Ceza {
    private final int cezaId;
    private final String uyeAdi;
    private final String kitapAdi;
    private final int gecikmeGunu;
    private final double tutar;
    private final String tarih;

    public Ceza(int cezaId, String uyeAdi, String kitapAdi, int gecikmeGunu, double tutar, String tarih) {
        this.cezaId = cezaId;
        this.uyeAdi = uyeAdi;
        this.kitapAdi = kitapAdi;
        this.gecikmeGunu = gecikmeGunu;
        this.tutar = tutar;
        this.tarih = tarih;
    }

    public int getCezaId() {
        return cezaId;
    }

    public String getUyeAdi() {
        return uyeAdi;
    }

    public String getKitapAdi() {
        return kitapAdi;
    }

    public int getGecikmeGunu() {
        return gecikmeGunu;
    }

    public double getTutar() {
        return tutar;
    }

    public String getTarih() {
        return tarih;
    }
}