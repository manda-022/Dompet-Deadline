package com.dompetdeadline.service;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KeuanganService {

    public long hitungTotalPemasukanBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        return daftarTransaksi.stream()
                .filter(t -> YearMonth.from(t.getTanggal()).equals(bulan))
                .filter(t -> t.getJenisTransaksi() == JenisTransaksi.PEMASUKAN)
                .mapToLong(Transaksi::getJumlah)
                .sum();
    }

    public long hitungTotalPengeluaranBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        return daftarTransaksi.stream()
                .filter(t -> YearMonth.from(t.getTanggal()).equals(bulan))
                .filter(t -> t.getJenisTransaksi() == JenisTransaksi.PENGELUARAN)
                .mapToLong(Transaksi::getJumlah)
                .sum();
    }

    public long hitungSisaUangBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        long pemasukan = hitungTotalPemasukanBulan(daftarTransaksi, bulan);
        long pengeluaran = hitungTotalPengeluaranBulan(daftarTransaksi, bulan);
        return pemasukan - pengeluaran;
    }

    public long hitungTotalBiayaTugasAktif(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .mapToLong(Tugas::getTotalBiaya)
                .sum();
    }

    public Map<String, Long> hitungPengeluaranPerKategori(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        Map<String, Long> agregat = daftarTransaksi.stream()
                .filter(t -> YearMonth.from(t.getTanggal()).equals(bulan))
                .filter(t -> t.getJenisTransaksi() == JenisTransaksi.PENGELUARAN)
                .collect(Collectors.groupingBy(
                        Transaksi::getNamaKategori,
                        Collectors.summingLong(Transaksi::getJumlah)
                ));

        return agregat.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    public Transaksi validasiDanBuatTransaksi(String tanggalTeks, String jumlahTeks,
                                              Kategori kategori, Tugas tugasTerkait,
                                              String catatan) {
        if (tanggalTeks == null || tanggalTeks.trim().isEmpty()) {
            throw new IllegalArgumentException("Tanggal transaksi wajib diisi dengan format YYYY-MM-DD (contoh: 2026-11-30).");
        }
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(tanggalTeks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal tidak valid. Gunakan format YYYY-MM-DD (contoh: 2026-11-30).");
        }

        if (kategori == null) {
            throw new IllegalArgumentException("Kategori wajib dipilih. Jika belum ada, klik tombol '+ Kategori' terlebih dahulu.");
        }

        if (jumlahTeks == null || jumlahTeks.trim().isEmpty()) {
            throw new IllegalArgumentException("Jumlah uang wajib diisi dalam angka bulat Rupiah (contoh: 25000).");
        }
        String bersih = jumlahTeks.trim().replace(".", "").replace(",", "");
        long jumlah;
        try {
            jumlah = Long.parseLong(bersih);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah uang harus berupa bilangan bulat tanpa huruf atau desimal (contoh: 15000).");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah uang harus lebih besar dari Rp 0.");
        }

        Integer tugasId = null;
        String judulTugas = null;
        if (tugasTerkait != null && tugasTerkait.getId() > 0) {
            if (kategori.getJenis() == JenisTransaksi.PEMASUKAN) {
                throw new IllegalArgumentException("Transaksi pemasukan tidak dapat ditautkan ke tugas. Pilih 'Tidak ada tugas terkait' atau ubah jenis kategori ke Pengeluaran.");
            }
            tugasId = tugasTerkait.getId();
            judulTugas = tugasTerkait.getJudul();
        }

        Transaksi transaksi = new Transaksi();
        transaksi.setTanggal(tanggal);
        transaksi.setJumlah(jumlah);
        transaksi.setKategoriId(kategori.getId());
        transaksi.setNamaKategori(kategori.getNama());
        transaksi.setJenisTransaksi(kategori.getJenis());
        transaksi.setTugasId(tugasId);
        transaksi.setJudulTugas(judulTugas);
        transaksi.setCatatan(catatan == null ? "" : catatan.trim());
        return transaksi;
    }

    public void eksporKeCsv(List<Transaksi> daftarTransaksi, File fileTujuan) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileTujuan), StandardCharsets.UTF_8))) {
            writer.write("Tanggal,Kategori,Jenis,Jumlah,Tugas Terkait,Catatan");
            writer.newLine();

            for (Transaksi t : daftarTransaksi) {
                String tugas = (t.getJudulTugas() == null || t.getJudulTugas().isEmpty()) ? "-" : t.getJudulTugas();
                String catatan = (t.getCatatan() == null) ? "" : t.getCatatan();

                String line = String.join(",",
                        escapeCsv(t.getTanggal().toString()),
                        escapeCsv(t.getNamaKategori()),
                        escapeCsv(t.getJenisTransaksi().getLabel()),
                        String.valueOf(t.getJumlah()),
                        escapeCsv(tugas),
                        escapeCsv(catatan)
                );
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean perluKutipan = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return perluKutipan ? "\"" + escaped + "\"" : escaped;
    }
}
