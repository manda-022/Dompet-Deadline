package com.dompetdeadline.model;

import java.time.LocalDate;

public class Transaksi {
    private int id;
    private LocalDate tanggal;
    private long jumlah; // Bilangan bulat dalam rupiah
    private int kategoriId;
    private String namaKategori;
    private JenisTransaksi jenisTransaksi;
    private Integer tugasId; // Boleh null jika tidak terkait tugas
    private String judulTugas;
    private String catatan;

    public Transaksi() {
    }

    public Transaksi(int id, LocalDate tanggal, long jumlah, int kategoriId,
                     String namaKategori, JenisTransaksi jenisTransaksi,
                     Integer tugasId, String judulTugas, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.kategoriId = kategoriId;
        this.namaKategori = namaKategori;
        this.jenisTransaksi = jenisTransaksi;
        this.tugasId = tugasId;
        this.judulTugas = judulTugas;
        this.catatan = catatan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public long getJumlah() {
        return jumlah;
    }

    public void setJumlah(long jumlah) {
        this.jumlah = jumlah;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public JenisTransaksi getJenisTransaksi() {
        return jenisTransaksi;
    }

    public void setJenisTransaksi(JenisTransaksi jenisTransaksi) {
        this.jenisTransaksi = jenisTransaksi;
    }

    public Integer getTugasId() {
        return tugasId;
    }

    public void setTugasId(Integer tugasId) {
        this.tugasId = tugasId;
    }

    public String getJudulTugas() {
        return judulTugas;
    }

    public void setJudulTugas(String judulTugas) {
        this.judulTugas = judulTugas;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}
