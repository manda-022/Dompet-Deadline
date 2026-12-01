cd D:\codingan\Dompet-Deadline

@'
# Dompet Deadline

Aplikasi desktop berbasis Java Swing untuk membantu mahasiswa mengelola arus kas (pemasukan & pengeluaran) sekaligus memantau tenggat waktu (*deadline*) tugas kuliah dalam satu aplikasi terintegrasi.

## Masalah yang Diselesaikan
Mahasiswa sering kehabisan uang dan waktu di akhir bulan karena pengeluaran terkait perkuliahan (print laporan, jilid, pembelian komponen, kuota) tidak tercatat per tugas. **Dompet Deadline** menghubungkan setiap transaksi pengeluaran langsung ke tugas terkait sehingga biaya riil tiap tugas terpantau jelas.

## Tangkapan Layar / Demo
### Dashboard Utama
![Dashboard Utama Dompet Deadline](docs/dashboard.png)

### Halaman Transaksi
![Halaman Transaksi Dompet Deadline](docs/halamantransaksi.png)

### Halaman Tugas Kuliah
![Halaman Tugas Kuliah Dompet Deadline](docs/halamantugasKuliah.png)

## Fitur Utama
- **Manajemen Transaksi (CRUD & Sorting):** Mencatat pemasukan/pengeluaran, menambah kategori kustom, menautkan pengeluaran ke tugas, dan mengurutkan tabel berdasarkan kolom.
- **Manajemen Tugas Kuliah:** Mengelola judul, mata kuliah, tenggat waktu, tingkat prioritas, status selesai, serta total biaya otomatis per tugas.
- **Dashboard Satu Layar:** Menampilkan sisa uang bulan berjalan, total biaya tugas aktif, 3 tenggat terdekat, dan grafik pengeluaran per kategori.
- **Grafik Batang Kustom (`paintComponent`):** Visualisasi pengeluaran bulanan per kategori yang digambar langsung tanpa pustaka grafik eksternal.
- **Pengingat Tenggat Otomatis:** Pemeriksaan berkala menggunakan `Timer` dengan notifikasi `SystemTray` (atau dialog cadangan) untuk tugas yang jatuh tempo dalam 24 jam.
- **Ekspor CSV & Penyimpanan SQLite:** Ekspor riwayat transaksi ke berkas `.csv` dan penyimpanan permanen di direktori pengguna (`~/.dompet-deadline/dompet_deadline.db`).

## Struktur Proyek
```text
dompet-deadline/
├── pom.xml
├── LICENSE
├── README.md
├── docs/
│   ├── dashboard.png
│   ├── transaksi.png
│   └── tugasKuliah.png
└── src/
    ├── main/java/com/dompetdeadline/
    │   ├── Main.java
    │   ├── model/          # Entitas data (Transaksi, Tugas, Kategori, Enum)
    │   ├── repository/     # Koneksi SQLite & operasi JDBC (PreparedStatement)
    │   ├── service/        # Logika perhitungan keuangan, tenggat mendesak, & ekspor CSV
    │   └── view/           # Antarmuka Java Swing, grafik custom, & pengingat tenggat
    └── test/java/com/dompetdeadline/service/
        └── DompetDeadlineServiceTest.java

## Cara Menjalankan
### 1. Melalui File JAR (Releases)
```bash
java --enable-native-access=ALL-UNNAMED -jar "DompetDeadline.jar"

### 2.Kompilasi & Jalankan Langsung dari Kode Sumber
```bash
New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = (Get-ChildItem -Path src\main\java -Filter "*.java" -Recurse).FullName
javac -encoding UTF-8 -d out -cp "lib\*" $sources
java --enable-native-access=ALL-UNNAMED -cp "out;lib\*" com.dompetdeadline.Main

### 3.Membuat File Executable JAR Manual (Tanpa Maven)
```bash
jar cfe "DompetDeadline.jar" com.dompetdeadline.Main -C out .

### 4.Menjalankan Unit Test JUnit 5 (Tanpa Maven)
```bash
New-Item -ItemType Directory -Force -Path test-out | Out-Null
$testSources = (Get-ChildItem -Path src\test\java -Filter "*.java" -Recurse).FullName
javac -encoding UTF-8 -d test-out -cp "out;lib\*;test-lib\*" $testSources

java -jar "test-lib\junit-platform-console-standalone-1.11.0.jar" execute `
  --class-path "out" `
  --class-path "test-out" `
  --class-path "lib\sqlite-jdbc-3.46.1.3.jar" `
  --scan-class-path

### 5.Menggunakan Apache Maven
```bash
mvn test
mvn clean package
java -jar target/DompetDeadline-1.0.0.jar
