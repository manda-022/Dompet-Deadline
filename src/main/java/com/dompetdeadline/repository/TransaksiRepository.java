package com.dompetdeadline.repository;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiRepository {
    private final DatabaseManager dbManager;

    public TransaksiRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Transaksi> findAllWithDetails() throws SQLException {
        String sql =
                "SELECT tr.id, tr.tanggal, tr.jumlah, tr.kategori_id, k.nama AS nama_kategori, " +
                "       k.jenis AS jenis_transaksi, tr.tugas_id, tu.judul AS judul_tugas, tr.catatan " +
                "FROM transaksi tr " +
                "JOIN kategori k ON k.id = tr.kategori_id " +
                "LEFT JOIN tugas tu ON tu.id = tr.tugas_id " +
                "ORDER BY tr.tanggal DESC, tr.id DESC";

        List<Transaksi> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int rawTugasId = rs.getInt("tugas_id");
                Integer tugasId = rs.wasNull() ? null : rawTugasId;

                list.add(new Transaksi(
                        rs.getInt("id"),
                        LocalDate.parse(rs.getString("tanggal")),
                        rs.getLong("jumlah"),
                        rs.getInt("kategori_id"),
                        rs.getString("nama_kategori"),
                        JenisTransaksi.valueOf(rs.getString("jenis_transaksi")),
                        tugasId,
                        rs.getString("judul_tugas"),
                        rs.getString("catatan")
                ));
            }
        }
        return list;
    }

    public void insert(Transaksi transaksi) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transaksi.getTanggal().toString());
            ps.setLong(2, transaksi.getJumlah());
            ps.setInt(3, transaksi.getKategoriId());
            if (transaksi.getTugasId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, transaksi.getTugasId());
            }
            ps.setString(5, transaksi.getCatatan() == null ? "" : transaksi.getCatatan().trim());
            ps.executeUpdate();
        }
    }

    public void update(Transaksi transaksi) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transaksi.getTanggal().toString());
            ps.setLong(2, transaksi.getJumlah());
            ps.setInt(3, transaksi.getKategoriId());
            if (transaksi.getTugasId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, transaksi.getTugasId());
            }
            ps.setString(5, transaksi.getCatatan() == null ? "" : transaksi.getCatatan().trim());
            ps.setInt(6, transaksi.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}