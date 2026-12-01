package com.dompetdeadline.model;

public enum JenisTransaksi {
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran");

    private final String label;

    JenisTransaksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
