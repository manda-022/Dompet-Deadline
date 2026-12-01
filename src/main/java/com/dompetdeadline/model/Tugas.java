package com.dompetdeadline.model;

import java.time.LocalDateTime;

public class Tugas {
    private int id;
    private String judul;
    private String mataKuliah;
    private LocalDateTime tenggat;
    private Prioritas prioritas;
    private boolean selesai;
    private long totalBiaya; // Bilangan bulat dalam rupiah

    public Tugas() {
    }

    public Tugas(int id, String judul, String mataKuliah, LocalDateTime tenggat,
                 Prioritas prioritas, boolean selesai, long totalBiaya) {
        this.id = id;
        this.judul = judul;
        this.mataKuliah = mataKuliah;
        this.tenggat = tenggat;
        this.prioritas = prioritas;
        this.selesai = selesai;
        this.totalBiaya = totalBiaya;
    }

    public Tugas(String judul, String mataKuliah, LocalDateTime tenggat, Prioritas prioritas) {
        this(0, judul, mataKuliah, tenggat, prioritas, false, 0L);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getMataKuliah() {
        return mataKuliah;
    }

    public void setMataKuliah(String mataKuliah) {
        this.mataKuliah = mataKuliah;
    }

    public LocalDateTime getTenggat() {
        return tenggat;
    }

    public void setTenggat(LocalDateTime tenggat) {
        this.tenggat = tenggat;
    }

    public Prioritas getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(Prioritas prioritas) {
        this.prioritas = prioritas;
    }

    public boolean isSelesai() {
        return selesai;
    }

    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(long totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    @Override
    public String toString() {
        if (id == 0) {
            return judul;
        }
        return judul + " (" + mataKuliah + ")";
    }
}
