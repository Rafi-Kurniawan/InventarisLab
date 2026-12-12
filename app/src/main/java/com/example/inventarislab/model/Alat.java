package com.example.inventarislab.model;

import java.io.Serializable;
import java.util.Calendar;

public class Alat implements Serializable {
    private int id;
    private String namaAlat;
    private String deskripsi;
    private String merk;
    private String garansi;
    private int tahunBeli;
    private int jumlahUnit;
    private String kondisi;
    private String lokasi;
    private String fotoAlat;
    private String fotoUrl;

    public Alat() {
    }

    public Alat(int id, String namaAlat, String deskripsi, String merk, String garansi, int tahunBeli, int jumlahUnit, String kondisi, String lokasi, String fotoAlat, String fotoUrl) {
        this.id = id;
        this.namaAlat = namaAlat;
        this.deskripsi = deskripsi;
        this.merk = merk;
        this.garansi = garansi;
        this.tahunBeli = tahunBeli;
        this.jumlahUnit = jumlahUnit;
        this.kondisi = kondisi;
        this.lokasi = lokasi;
        this.fotoAlat = fotoAlat;
        this.fotoUrl = fotoUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaAlat() {
        return namaAlat;
    }

    public void setNamaAlat(String namaAlat) {
        this.namaAlat = namaAlat;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public String getGaransi() {
        return garansi;
    }

    public void setGaransi(String garansi) {
        this.garansi = garansi;
    }

    public int getTahunBeli() {
        return tahunBeli;
    }

    public void setTahunBeli(int tahunBeli) {
        this.tahunBeli = tahunBeli;
    }

    public int getJumlahUnit() {
        return jumlahUnit;
    }

    public void setJumlahUnit(int jumlahUnit) {
        this.jumlahUnit = jumlahUnit;
    }

    public String getKondisi() {
        return kondisi;
    }

    public void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    public String getFotoAlat() {
        return fotoAlat;
    }

    public void setFotoAlat(String fotoAlat) {
        this.fotoAlat = fotoAlat;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public String getStatus() {
        if (jumlahUnit <= 0) {
            return "Habis";
        } else if (jumlahUnit <= 2) {
            return "Terbatas";
        } else {
            return "Tersedia";
        }
    }

    public int getUmurAlat() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int umur = currentYear - tahunBeli;
        return Math.max(0, umur);
    }
}
