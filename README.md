# Dompet Deadline

Aplikasi desktop berbasis Java Swing untuk membantu mahasiswa mengelola arus kas (pemasukan & pengeluaran) sekaligus memantau tenggat waktu (*deadline*) tugas kuliah dalam satu aplikasi terintegrasi.

## Masalah yang Diselesaikan
Mahasiswa sering kehabisan uang dan waktu di akhir bulan karena pengeluaran terkait perkuliahan (print laporan, jilid, pembelian komponen, kuota) tidak tercatat per tugas. **Dompet Deadline** menghubungkan setiap transaksi pengeluaran langsung ke tugas terkait sehingga biaya riil tiap tugas terpantau jelas.

## Tangkapan Layar / Demo
*(Tambahkan tangkapan layar tampilan Dashboard, Grafik Batang, dan Tabel Transaksi di sini sebelum mengumpulkan)*

## Fitur Utama
- **Manajemen Transaksi (CRUD & Sorting):** Mencatat pemasukan/pengeluaran, menambah kategori kustom, menautkan pengeluaran ke tugas, dan mengurutkan tabel berdasarkan kolom.
- **Manajemen Tugas Kuliah:** Mengelola judul, mata kuliah, tenggat waktu, tingkat prioritas, status selesai, serta total biaya otomatis per tugas.
- **Dashboard Satu Layar:** Menampilkan sisa uang bulan berjalan, total biaya tugas aktif, 3 tenggat terdekat, dan grafik pengeluaran per kategori.
- **Grafik Batang Kustom (`paintComponent`):** Visualisasi pengeluaran bulanan per kategori yang digambar langsung tanpa pustaka grafik eksternal.
- **Pengingat Tenggat Otomatis:** Pemeriksaan berkala menggunakan `Timer` dengan notifikasi `SystemTray` (atau dialog cadangan) untuk tugas yang jatuh tempo dalam 24 jam.
- **Ekspor CSV & Penyimpanan SQLite:** Ekspor riwayat transaksi ke berkas `.csv` dan penyimpanan permanen di direktori pengguna (`~/.dompet-deadline/dompet_deadline.db`).

## Cara Menjalankan
### 1. Melalui File JAR (Releases)
```bash
java -jar DompetDeadline-1.0.0.jar
