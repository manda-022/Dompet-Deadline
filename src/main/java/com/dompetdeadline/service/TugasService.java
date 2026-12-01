package com.dompetdeadline.service;

import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Tugas;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TugasService {
    public static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public List<Tugas> ambilTigaTenggatTerdekat(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .limit(3)
                .collect(Collectors.toList());
    }

    public List<Tugas> cariTugasMendesak24Jam(List<Tugas> daftarTugas, LocalDateTime waktuSekarang) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .filter(t -> {
                    long selisihMenit = Duration.between(waktuSekarang, t.getTenggat()).toMinutes();
                    return selisihMenit > 0 && selisihMenit <= 24 * 60;
                })
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .collect(Collectors.toList());
    }

    public Tugas validasiDanBuatTugas(String judul, String mataKuliah,
                                      String tenggatTeks, Prioritas prioritas) {
        if (judul == null || judul.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul tugas tidak boleh kosong. Masukkan nama tugas, misalnya 'Laporan Praktikum PBO'.");
        }
        if (mataKuliah == null || mataKuliah.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama mata kuliah wajib diisi (contoh: 'Pemrograman Berorientasi Objek').");
        }
        if (tenggatTeks == null || tenggatTeks.trim().isEmpty()) {
            throw new IllegalArgumentException("Tenggat wajib diisi dengan format YYYY-MM-DD HH:mm (contoh: 2026-12-05 23:59).");
        }

        LocalDateTime tenggat;
        try {
            tenggat = LocalDateTime.parse(tenggatTeks.trim(), FORMAT_TENGGAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tenggat salah. Gunakan format YYYY-MM-DD HH:mm (contoh: 2026-12-05 23:59).");
        }

        if (prioritas == null) {
            throw new IllegalArgumentException("Prioritas tugas wajib dipilih (Tinggi, Sedang, atau Rendah).");
        }

        return new Tugas(judul.trim(), mataKuliah.trim(), tenggat, prioritas);
    }
}
