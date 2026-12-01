package com.dompetdeadline.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private final String jdbcUrl;

    public DatabaseManager() {
        Path appDir = Paths.get(System.getProperty("user.home"), ".dompet-deadline");
        try {
            Files.createDirectories(appDir);
        } catch (IOException e) {
            throw new RuntimeException("Gagal membuat folder database di direktori pengguna: " + appDir, e);
        }
        Path dbFile = appDir.resolve("dompet_deadline.db");
        this.jdbcUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public void initDatabase() throws SQLException {
        String createKategoriTable =
                "CREATE TABLE IF NOT EXISTS kategori (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  nama TEXT NOT NULL," +
                "  jenis TEXT NOT NULL CHECK (jenis IN ('PEMASUKAN', 'PENGELUARAN'))" +
                ");";

        String createTugasTable =
                "CREATE TABLE IF NOT EXISTS tugas (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  judul TEXT NOT NULL," +
                "  mata_kuliah TEXT NOT NULL," +
                "  tenggat TEXT NOT NULL," +
                "  prioritas TEXT NOT NULL CHECK (prioritas IN ('TINGGI', 'SEDANG', 'RENDAH'))," +
                "  selesai INTEGER NOT NULL DEFAULT 0" +
                ");";

        String createTransaksiTable =
                "CREATE TABLE IF NOT EXISTS transaksi (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  tanggal TEXT NOT NULL," +
                "  jumlah INTEGER NOT NULL," +
                "  kategori_id INTEGER NOT NULL," +
                "  tugas_id INTEGER NULL," +
                "  catatan TEXT," +
                "  FOREIGN KEY (kategori_id) REFERENCES kategori(id) ON DELETE RESTRICT," +
                "  FOREIGN KEY (tugas_id) REFERENCES tugas(id) ON DELETE SET NULL" +
                ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createKategoriTable);
            stmt.execute(createTugasTable);
            stmt.execute(createTransaksiTable);
            seedDefaultKategori(conn);
        }
    }

    private void seedDefaultKategori(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM kategori";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        String[][] defaults = {
                {"Uang Saku", "PEMASUKAN"},
                {"Beasiswa", "PEMASUKAN"},
                {"Freelance / Proyek", "PEMASUKAN"},
                {"Makan & Minum", "PENGELUARAN"},
                {"Print & Jilid Laporan", "PENGELUARAN"},
                {"Buku & Alat Tulis", "PENGELUARAN"},
                {"Kuota & Internet", "PENGELUARAN"},
                {"Transportasi", "PENGELUARAN"}
        };

        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (String[] item : defaults) {
                ps.setString(1, item[0]);
                ps.setString(2, item[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
