package com.dompetdeadline.repository;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriRepository {
    private final DatabaseManager dbManager;

    public KategoriRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Kategori> findAll() throws SQLException {
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis ASC, nama ASC";
        List<Kategori> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        JenisTransaksi.valueOf(rs.getString("jenis"))
                ));
            }
        }
        return list;
    }

    public List<Kategori> findByJenis(JenisTransaksi jenis) throws SQLException {
        String sql = "SELECT id, nama, jenis FROM kategori WHERE jenis = ? ORDER BY nama ASC";
        List<Kategori> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, jenis.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Kategori(
                            rs.getInt("id"),
                            rs.getString("nama"),
                            JenisTransaksi.valueOf(rs.getString("jenis"))
                    ));
                }
            }
        }
        return list;
    }

    public boolean exists(String nama, JenisTransaksi jenis) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kategori WHERE LOWER(TRIM(nama)) = LOWER(TRIM(?)) AND jenis = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jenis.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(Kategori kategori) throws SQLException {
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kategori.getNama().trim());
            ps.setString(2, kategori.getJenis().name());
            ps.executeUpdate();
        }
    }
}