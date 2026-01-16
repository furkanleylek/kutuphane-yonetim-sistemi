package com.kutuphane.models;

public class Kitap {
    private final int kitapId;
    private final String kitapAdi;
    private final String yazar;
    private final int kategoriId;
    private final String kategoriAdi;
    private final String yayinevi;
    private final int basimYili;
    private final int toplamAdet;
    private final int mevcutAdet;

    public Kitap(int kitapId, String kitapAdi, String yazar, int kategoriId, String kategoriAdi,
            String yayinevi, int basimYili, int toplamAdet, int mevcutAdet) {
        this.kitapId = kitapId;
        this.kitapAdi = kitapAdi;
        this.yazar = yazar;
        this.kategoriId = kategoriId;
        this.kategoriAdi = kategoriAdi;
        this.yayinevi = yayinevi;
        this.basimYili = basimYili;
        this.toplamAdet = toplamAdet;
        this.mevcutAdet = mevcutAdet;
    }

    public int getKitapId() {
        return kitapId;
    }

    public String getKitapAdi() {
        return kitapAdi;
    }

    public String getYazar() {
        return yazar;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public String getKategoriAdi() {
        return kategoriAdi;
    }

    public String getYayinevi() {
        return yayinevi;
    }

    public int getBasimYili() {
        return basimYili;
    }

    public int getToplamAdet() {
        return toplamAdet;
    }

    public int getMevcutAdet() {
        return mevcutAdet;
    }
}