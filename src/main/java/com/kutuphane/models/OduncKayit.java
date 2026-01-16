package com.kutuphane.models;

public class OduncKayit {
    private final int oduncId;
    private final String uyeAdi;
    private final String kitapAdi;
    private final String oduncTarihi;
    private final String sonTeslimTarihi;
    private final String teslimTarihi;

    public OduncKayit(int oduncId, String uyeAdi, String kitapAdi, String oduncTarihi, String sonTeslimTarihi,
            String teslimTarihi) {
        this.oduncId = oduncId;
        this.uyeAdi = uyeAdi;
        this.kitapAdi = kitapAdi;
        this.oduncTarihi = oduncTarihi;
        this.sonTeslimTarihi = sonTeslimTarihi;
        this.teslimTarihi = teslimTarihi;
    }

    public int getOduncId() {
        return oduncId;
    }

    public String getUyeAdi() {
        return uyeAdi;
    }

    public String getKitapAdi() {
        return kitapAdi;
    }

    public String getOduncTarihi() {
        return oduncTarihi;
    }

    public String getSonTeslimTarihi() {
        return sonTeslimTarihi;
    }

    public String getTeslimTarihi() {
        return teslimTarihi;
    }
}