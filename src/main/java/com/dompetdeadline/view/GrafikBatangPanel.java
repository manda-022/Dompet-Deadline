package com.dompetdeadline.view;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GrafikBatangPanel extends JPanel {
    private static final Color[] PALET_WARNA = {
            new Color(37, 99, 235),
            new Color(16, 185, 129),
            new Color(245, 158, 11),
            new Color(239, 68, 68),
            new Color(139, 92, 246),
            new Color(20, 184, 166),
            new Color(249, 115, 22)
    };

    private Map<String, Long> dataPengeluaran = Collections.emptyMap();
    private final List<Rectangle> areaBatang = new ArrayList<>();
    private final List<String> infoTooltip = new ArrayList<>();

    public GrafikBatangPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(480, 300));
        setToolTipText("");
    }

    public void setDataPengeluaran(Map<String, Long> dataPengeluaran) {
        this.dataPengeluaran = (dataPengeluaran == null)
                ? Collections.emptyMap()
                : new LinkedHashMap<>(dataPengeluaran);
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        for (int i = 0; i < areaBatang.size(); i++) {
            if (areaBatang.get(i).contains(event.getPoint())) {
                return infoTooltip.get(i);
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        areaBatang.clear();
        infoTooltip.clear();

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            if (dataPengeluaran.isEmpty()) {
                g2.setColor(new Color(107, 114, 128));
                g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
                String pesan = "Belum ada pengeluaran pada bulan ini.";
                FontMetrics fm = g2.getFontMetrics();
                int x = (width - fm.stringWidth(pesan)) / 2;
                int y = height / 2;
                g2.drawString(pesan, Math.max(10, x), y);
                return;
            }

            int marginKiri = 78;
            int marginKanan = 24;
            int marginAtas = 32;
            int marginBawah = 54;

            int areaLebar = width - marginKiri - marginKanan;
            int areaTinggi = height - marginAtas - marginBawah;
            if (areaLebar <= 40 || areaTinggi <= 40) {
                return;
            }

            long nilaiMaksimum = dataPengeluaran.values().stream().mapToLong(Long::longValue).max().orElse(1L);
            if (nilaiMaksimum <= 0) {
                nilaiMaksimum = 1L;
            }

            // Garis grid horizontal dan label sumbu Y (4 tingkat)
            int jumlahGrid = 4;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            FontMetrics fmY = g2.getFontMetrics();
            for (int i = 0; i <= jumlahGrid; i++) {
                int yGaris = marginAtas + areaTinggi - (i * areaTinggi / jumlahGrid);
                long nilaiGrid = (nilaiMaksimum * i) / jumlahGrid;

                g2.setColor(new Color(229, 231, 235));
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(marginKiri, yGaris, marginKiri + areaLebar, yGaris);

                String labelY = FormatUtil.formatRingkasRupiah(nilaiGrid);
                g2.setColor(new Color(75, 85, 99));
                g2.drawString(labelY, marginKiri - fmY.stringWidth(labelY) - 8, yGaris + (fmY.getAscent() / 2) - 1);
            }

            // Sumbu X dan Sumbu Y utama
            g2.setColor(new Color(55, 65, 81));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(marginKiri, marginAtas, marginKiri, marginAtas + areaTinggi);
            g2.drawLine(marginKiri, marginAtas + areaTinggi, marginKiri + areaLebar, marginAtas + areaTinggi);

            int jumlahBatang = dataPengeluaran.size();
            int lebarSlot = areaLebar / jumlahBatang;
            int lebarBatang = Math.max(18, Math.min(64, (int) (lebarSlot * 0.6)));

            int index = 0;
            Font fontLabel = new Font("SansSerif", Font.PLAIN, 11);
            Font fontNilai = new Font("SansSerif", Font.BOLD, 10);

            for (Map.Entry<String, Long> entry : dataPengeluaran.entrySet()) {
                String kategori = entry.getKey();
                long nilai = entry.getValue();

                int tinggiBatang = (int) ((nilai * areaTinggi) / nilaiMaksimum);
                int xTengahSlot = marginKiri + (index * lebarSlot) + (lebarSlot / 2);
                int xBatang = xTengahSlot - (lebarBatang / 2);
                int yBatang = marginAtas + areaTinggi - tinggiBatang;

                Color warnaBatang = PALET_WARNA[index % PALET_WARNA.length];
                g2.setColor(warnaBatang);
                g2.fillRect(xBatang, yBatang, lebarBatang, tinggiBatang);

                areaBatang.add(new Rectangle(xBatang, yBatang, lebarBatang, Math.max(tinggiBatang, 8)));
                infoTooltip.add(kategori + ": " + FormatUtil.formatRupiah(nilai));

                // Label nilai ringkas di atas batang (hanya tampil jika muat agar tidak bertumpuk)
                g2.setFont(fontNilai);
                FontMetrics fmNilai = g2.getFontMetrics();
                String teksNilai = FormatUtil.formatRingkasRupiah(nilai);
                if (fmNilai.stringWidth(teksNilai) <= lebarSlot - 4) {
                    g2.setColor(new Color(31, 41, 55));
                    int xTeksNilai = xTengahSlot - (fmNilai.stringWidth(teksNilai) / 2);
                    g2.drawString(teksNilai, xTeksNilai, Math.max(marginAtas - 4, yBatang - 5));
                }

                // Label kategori di bawah sumbu X (dipotong rapi sesuai lebar slot agar tidak bertumpuk)
                g2.setFont(fontLabel);
                FontMetrics fmLabel = g2.getFontMetrics();
                String labelSumbuX = potongTeksSesuaiLebar(kategori, fmLabel, lebarSlot - 6);
                g2.setColor(new Color(31, 41, 55));
                int xLabel = xTengahSlot - (fmLabel.stringWidth(labelSumbuX) / 2);
                g2.drawString(labelSumbuX, xLabel, marginAtas + areaTinggi + 18);

                index++;
            }
        } finally {
            g2.dispose();
        }
    }

    private String potongTeksSesuaiLebar(String teks, FontMetrics fm, int batasLebar) {
        if (batasLebar <= 12) {
            return "..";
        }
        if (fm.stringWidth(teks) <= batasLebar) {
            return teks;
        }
        String hasil = teks;
        while (hasil.length() > 1 && fm.stringWidth(hasil + "..") > batasLebar) {
            hasil = hasil.substring(0, hasil.length() - 1);
        }
        return hasil + "..";
    }
}
