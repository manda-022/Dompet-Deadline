package com.dompetdeadline.view;

import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.TugasService;

import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.AWTException;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DeadlineNotifier {
    private final TugasService tugasService;
    private final Component parentComponent;
    private final Timer timer;
    private final Set<Integer> tugasSudahDinotifikasi = new HashSet<>();

    private List<Tugas> daftarTugasTerbaru = Collections.emptyList();
    private TrayIcon trayIcon;

    public DeadlineNotifier(TugasService tugasService, Component parentComponent) {
        this.tugasService = tugasService;
        this.parentComponent = parentComponent;
        inisialisasiSystemTray();

        // Memeriksa tenggat setiap 60 detik
        this.timer = new Timer(60_000, e -> periksaTenggat());
        this.timer.setRepeats(true);
    }

    private void inisialisasiSystemTray() {
        if (!SystemTray.isSupported()) {
            return;
        }
        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image iconImage = buatIkonSederhana();
            trayIcon = new TrayIcon(iconImage, "Dompet Deadline - Pengingat Tenggat");
            trayIcon.setImageAutoSize(true);
            tray.add(trayIcon);
        } catch (AWTException e) {
            trayIcon = null;
        }
    }

    private Image buatIkonSederhana() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(37, 99, 235));
        g2.fillOval(1, 1, 14, 14);
        g2.setColor(Color.WHITE);
        g2.fillRect(7, 4, 2, 5);
        g2.fillRect(7, 10, 2, 2);
        g2.dispose();
        return img;
    }

    public void mulai() {
        timer.start();
    }

    public void hentikan() {
        timer.stop();
        if (trayIcon != null && SystemTray.isSupported()) {
            SystemTray.getSystemTray().remove(trayIcon);
        }
    }

    public void resetNotifikasiTugas(int tugasId) {
        tugasSudahDinotifikasi.remove(tugasId);
    }

    public void perbaruiDaftarTugasDanPeriksa(List<Tugas> daftarTugas) {
        this.daftarTugasTerbaru = daftarTugas;
        periksaTenggat();
    }

    public void periksaTenggat() {
        List<Tugas> tugasMendesak = tugasService.cariTugasMendesak24Jam(daftarTugasTerbaru, LocalDateTime.now());
        StringBuilder pesanGabungan = new StringBuilder();

        for (Tugas t : tugasMendesak) {
            if (!tugasSudahDinotifikasi.contains(t.getId())) {
                tugasSudahDinotifikasi.add(t.getId());
                pesanGabungan.append("• ")
                        .append(t.getJudul())
                        .append(" (").append(t.getMataKuliah()).append(") — Tenggat: ")
                        .append(t.getTenggat().format(TugasService.FORMAT_TENGGAT))
                        .append("\n");
            }
        }

        if (pesanGabungan.length() == 0) {
            return;
        }

        String judulNotif = "Pengingat Tenggat Tugas (< 24 Jam)";
        String isiNotif = pesanGabungan.toString().trim();

        if (trayIcon != null) {
            trayIcon.displayMessage(judulNotif, isiNotif, TrayIcon.MessageType.WARNING);
        } else {
            JOptionPane.showMessageDialog(
                    parentComponent,
                    isiNotif,
                    judulNotif,
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
