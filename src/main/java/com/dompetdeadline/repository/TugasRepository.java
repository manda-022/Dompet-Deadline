package com.dompetdeadline.repository;

import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Tugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TugasRepository {
    private final DatabaseManager dbManager;

    public TugasRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Tugas> findAllWithTotalBiaya() throws SQLException {
        String sql =
                "SELECT t.id, t.judul, t.mata_kuliah, t.tenggat, t.prioritas, t.selesai, " +
                "       COALESCE(SUM(CASE WHEN k.jenis = 'PENGELUARAN' THEN tr.jumlah ELSE 0 END), 0) AS total_biaya " +
                "FROM tugas t " +
                "LEFT JOIN transaksi tr ON tr.tugas_id = t.id " +
                "LEFT JOIN kategori k ON k.id = tr.kategori_id " +
                "GROUP BY t.id, t.judul, t.mata_kuliah, t.tenggat, t.prioritas, t.selesai " +
                "ORDER BY t.selesai ASC, t.tenggat ASC";

        List<Tugas> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Tugas(
                        rs.getInt("id"),
                        rs.getString("judul"),
                        rs.getString("mata_kuliah"),
                        LocalDateTime.parse(rs.getString("tenggat")),
                        Prioritas.valueOf(rs.getString("prioritas")),
                        rs.getInt("selesai") == 1,
                        rs.getLong("total_biaya")
                ));
            }
        }
        return list;
    }

    public void insert(Tugas tugas) throws SQLException {
        String sql = "INSERT INTO tugas (judul, mata_kuliah, tenggat, prioritas, selesai) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tugas.getJudul().trim());
            ps.setString(2, tugas.getMataKuliah().trim());
            ps.setString(3, tugas.getTenggat().toString());
            ps.setString(4, tugas.getPrioritas().name());
            ps.setInt(5, tugas.isSelesai() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void update(Tugas tugas) throws SQLException {
        String sql = "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, prioritas = ?, selesai = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tugas.getJudul().trim());
            ps.setString(2, tugas.getMataKuliah().trim());
            ps.setString(3, tugas.getTenggat().toString());
            ps.setString(4, tugas.getPrioritas().name());
            ps.setInt(5, tugas.isSelesai() ? 1 : 0);
            ps.setInt(6, tugas.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatusSelesai(int id, boolean selesai) throws SQLException {
        String sql = "UPDATE tugas SET selesai = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selesai ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tugas WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
