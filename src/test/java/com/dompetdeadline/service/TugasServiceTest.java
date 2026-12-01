package com.dompetdeadline.service;

import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Tugas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TugasServiceTest {
    private TugasService service;

    @BeforeEach
    void setUp() {
        service = new TugasService();
    }

    @Test
    void testAmbilTigaTenggatTerdekat() {
        LocalDateTime base = LocalDateTime.of(2026, 11, 30, 10, 0);
        List<Tugas> semua = Arrays.asList(
                new Tugas(1, "Tugas D", "MK4", base.plusDays(5), Prioritas.RENDAH, false, 0),
                new Tugas(2, "Tugas Selesai", "MK1", base.plusHours(2), Prioritas.TINGGI, true, 0),
                new Tugas(3, "Tugas B", "MK2", base.plusDays(2), Prioritas.SEDANG, false, 0),
                new Tugas(4, "Tugas A", "MK1", base.plusHours(12), Prioritas.TINGGI, false, 0),
                new Tugas(5, "Tugas C", "MK3", base.plusDays(3), Prioritas.SEDANG, false, 0)
        );

        List<Tugas> terdekat = service.ambilTigaTenggatTerdekat(semua);
        assertEquals(3, terdekat.size());
        assertEquals("Tugas A", terdekat.get(0).getJudul());
        assertEquals("Tugas B", terdekat.get(1).getJudul());
        assertEquals("Tugas C", terdekat.get(2).getJudul());
    }

    @Test
    void testCariTugasMendesak24Jam() {
        LocalDateTime sekarang = LocalDateTime.of(2026, 11, 30, 18, 0);
        List<Tugas> semua = Arrays.asList(
                new Tugas(1, "Besok Pagi", "PBO", sekarang.plusHours(14), Prioritas.TINGGI, false, 0),
                new Tugas(2, "Tepat 24 Jam", "Basdat", sekarang.plusHours(24), Prioritas.SEDANG, false, 0),
                new Tugas(3, "Lusa", "Jarkom", sekarang.plusHours(36), Prioritas.RENDAH, false, 0),
                new Tugas(4, "Sudah Selesai", "PBO", sekarang.plusHours(5), Prioritas.TINGGI, true, 0)
        );

        List<Tugas> mendesak = service.cariTugasMendesak24Jam(semua, sekarang);
        assertEquals(2, mendesak.size());
        assertEquals("Besok Pagi", mendesak.get(0).getJudul());
        assertEquals("Tepat 24 Jam", mendesak.get(1).getJudul());
    }

    @Test
    void testValidasiTugasFormatSalahMelemparPesanJelas() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.validasiDanBuatTugas("Laporan", "PBO", "30-11-2026", Prioritas.TINGGI)
        );
        assertEquals("Format tenggat salah. Gunakan format YYYY-MM-DD HH:mm (contoh: 2026-12-05 23:59).", ex.getMessage());
    }
}
