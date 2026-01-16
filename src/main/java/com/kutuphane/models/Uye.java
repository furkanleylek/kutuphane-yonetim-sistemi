package com.kutuphane.models;

public class Uye {
    private final int uyeId;
    private final String ad;
    private final String soyad;
    private final String telefon;
    private final String email;
    private final double toplamBorc;

    public Uye(int uyeId, String ad, String soyad, String telefon, String email, double toplamBorc) {
        this.uyeId = uyeId;
        this.ad = ad;
        this.soyad = soyad;
        this.telefon = telefon;
        this.email = email;
        this.toplamBorc = toplamBorc;
    }

    public int getUyeId() {
        return uyeId;
    }

    public String getAd() {
        return ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public String getTelefon() {
        return telefon;
    }

    public String getEmail() {
        return email;
    }

    public double getToplamBorc() {
        return toplamBorc;
    }
}