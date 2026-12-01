package com.dompetdeadline.service;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeuanganServiceTest {
    private KeuanganService service;

    @BeforeEach
    void setUp() {
        service = new KeuanganService();
    }

    @Test
    void testHitungSisaUangBulanBerjalan() {
        List<Transaksi> transaksi = Arrays.asList(
                new Transaksi(1, LocalDate.of(2026, 11, 2), 1_500_000L, 1, "Uang Saku", JenisTransaksi.PEMASUKAN, null, null, "Kiriman bulanan"),
                new Transaksi(2, LocalDate.of(2026, 11, 5), 350_000L, 4, "Makan & Minum", JenisTransaksi.PENGELUARAN, null, null, "Makan minggu 1"),
                new Transaksi(3, LocalDate.of(2026, 11, 10), 45_000L, 5, "Print & Jilid", JenisTransaksi.PENGELUARAN, 1, "Laporan PBO", "Cetak laporan"),
                new Transaksi(4, LocalDate.of(2026, 10, 28), 500_000L, 1, "Uang Saku", JenisTransaksi.PEMASUKAN, null, null, "Bulan lalu")
        );

        long sisaNovember = service.hitungSisaUangBulan(transaksi, YearMonth.of(2026, 11));
        assertEquals(1_105_000L, sisaNovember);
    }

    @Test
    void testHitungPengeluaranPerKategori() {
        List<Transaksi> transaksi = Arrays.asList(
                new Transaksi(1, LocalDate.of(2026, 11, 3), 20_000L, 5, "Print", JenisTransaksi.PENGELUARAN, 1, "Tugas 1", ""),
                new Transaksi(2, LocalDate.of(2026, 11, 8), 35_000L, 5, "Print", JenisTransaksi.PENGELUARAN, 2, "Tugas 2", ""),
                new Transaksi(3, LocalDate.of(2026, 11, 9), 120_000L, 4, "Makan", JenisTransaksi.PENGELUARAN, null, null, "")
        );

        Map<String, Long> hasil = service.hitungPengeluaranPerKategori(transaksi, YearMonth.of(2026, 11));
        assertEquals(2, hasil.size());
        assertEquals(120_000L, hasil.get("Makan"));
        assertEquals(55_000L, hasil.get("Print"));
    }

    @Test
    void testHitungTotalBiayaTugasAktif() {
        Tugas aktif1 = new Tugas(1, "Proyek PBO", "PBO", LocalDateTime.now().plusDays(2), Prioritas.TINGGI, false, 75_000L);
        Tugas aktif2 = new Tugas(2, "Makalah Jarkom", "Jarkom", LocalDateTime.now().plusDays(4), Prioritas.SEDANG, false, 25_000L);
        Tugas selesai = new Tugas(3, "Kuis Basis Data", "Basdat", LocalDateTime.now().minusDays(1), Prioritas.RENDAH, true, 50_000L);

        long totalAktif = service.hitungTotalBiayaTugasAktif(Arrays.asList(aktif1, aktif2, selesai));
        assertEquals(100_000L, totalAktif);
    }

    @Test
    void testEksporKeCsv(@TempDir Path tempDir) throws Exception {
        File csvFile = tempDir.resolve("uji_ekspor.csv").toFile();
        List<Transaksi> data = List.of(
                new Transaksi(1, LocalDate.of(2026, 11, 15), 30_000L, 5, "Print", JenisTransaksi.PENGELUARAN, 1, "Laporan, Bab 1", "Cetak warna")
        );

        service.eksporKeCsv(data, csvFile);
        List<String> lines = Files.readAllLines(csvFile.toPath());
        assertEquals(2, lines.size());
        assertEquals("Tanggal,Kategori,Jenis,Jumlah,Tugas Terkait,Catatan", lines.get(0));
        assertTrue(lines.get(1).contains("\"Laporan, Bab 1\""));
    }
}
