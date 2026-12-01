package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.KeuanganService;
import com.dompetdeadline.service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class MainFrame extends JFrame {
    private final KategoriRepository kategoriRepository;
    private final TugasRepository tugasRepository;
    private final TransaksiRepository transaksiRepository;

    private final DashboardPanel dashboardPanel;
    private final TransaksiPanel transaksiPanel;
    private final TugasPanel tugasPanel;
    private final DeadlineNotifier deadlineNotifier;

    private final JTabbedPane tabbedPane;
    private final JLabel lblStatusBar;

    public MainFrame(KategoriRepository kategoriRepository,
                     TugasRepository tugasRepository,
                     TransaksiRepository transaksiRepository) {
        this.kategoriRepository = kategoriRepository;
        this.tugasRepository = tugasRepository;
        this.transaksiRepository = transaksiRepository;

        KeuanganService keuanganService = new KeuanganService();
        TugasService tugasService = new TugasService();

        setTitle("Dompet Deadline — Pengelola Keuangan & Tenggat Tugas Mahasiswa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 640));
        setSize(1120, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        lblStatusBar = new JLabel("Siap.");
        lblStatusBar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, getBackground().darker()),
                new EmptyBorder(5, 12, 5, 12)
        ));

        deadlineNotifier = new DeadlineNotifier(tugasService, this);

        dashboardPanel = new DashboardPanel(keuanganService, tugasService);
        transaksiPanel = new TransaksiPanel(
                transaksiRepository,
                kategoriRepository,
                keuanganService,
                this::muatSemuaData,
                this::setStatusMessage
        );
        tugasPanel = new TugasPanel(
                tugasRepository,
                tugasService,
                this::muatSemuaData,
                deadlineNotifier::resetNotifikasiTugas,
                this::setStatusMessage
        );

        setJMenuBar(buatMenuBar());

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Transaksi", transaksiPanel);
        tabbedPane.addTab("Tugas Kuliah", tugasPanel);
        tabbedPane.addChangeListener(e -> perbaruiDefaultButton());

        add(tabbedPane, BorderLayout.CENTER);
        add(lblStatusBar, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                deadlineNotifier.hentikan();
            }
        });

        deadlineNotifier.mulai();
        muatSemuaData();
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuBerkas = new JMenu("Berkas");
        JMenuItem itemEksporCsv = new JMenuItem("Ekspor Transaksi ke CSV...");
        itemEksporCsv.addActionListener(e -> {
            tabbedPane.setSelectedComponent(transaksiPanel);
            transaksiPanel.eksporCsv();
        });

        JMenuItem itemMuatUlang = new JMenuItem("Muat Ulang Data");
        itemMuatUlang.addActionListener(e -> muatSemuaData());

        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.addActionListener(e -> {
            deadlineNotifier.hentikan();
            dispose();
            System.exit(0);
        });

        menuBerkas.add(itemEksporCsv);
        menuBerkas.add(itemMuatUlang);
        menuBerkas.addSeparator();
        menuBerkas.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem itemTentang = new JMenuItem("Tentang Dompet Deadline");
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Dompet Deadline v1.0.0\n" +
                "Aplikasi manajemen keuangan dan tenggat tugas kuliah mahasiswa.\n" +
                "Database tersimpan lokal di: " + System.getProperty("user.home") + "/.dompet-deadline/",
                "Tentang Aplikasi",
                JOptionPane.INFORMATION_MESSAGE
        ));
        menuBantuan.add(itemTentang);

        menuBar.add(menuBerkas);
        menuBar.add(menuBantuan);
        return menuBar;
    }

    private void perbaruiDefaultButton() {
        int index = tabbedPane.getSelectedIndex();
        if (index == 1) {
            getRootPane().setDefaultButton(transaksiPanel.getPrimaryButton());
        } else if (index == 2) {
            getRootPane().setDefaultButton(tugasPanel.getPrimaryButton());
        } else {
            getRootPane().setDefaultButton(null);
        }
    }

    private void setStatusMessage(String pesan) {
        lblStatusBar.setText(pesan);
    }

    public void muatSemuaData() {
        setStatusMessage("Memuat data dari database...");
        new SwingWorker<DataSnapshot, Void>() {
            @Override
            protected DataSnapshot doInBackground() throws Exception {
                List<Kategori> kategori = kategoriRepository.findAll();
                List<Tugas> tugas = tugasRepository.findAllWithTotalBiaya();
                List<Transaksi> transaksi = transaksiRepository.findAllWithDetails();
                return new DataSnapshot(kategori, tugas, transaksi);
            }

            @Override
            protected void done() {
                try {
                    DataSnapshot data = get();
                    dashboardPanel.perbaruiData(data.transaksi, data.tugas);
                    transaksiPanel.perbaruiData(data.transaksi, data.kategori, data.tugas);
                    tugasPanel.perbaruiData(data.tugas);
                    deadlineNotifier.perbaruiDaftarTugasDanPeriksa(data.tugas);
                    perbaruiDefaultButton();
                    setStatusMessage("Data termuat (" + data.transaksi.size() + " transaksi, " + data.tugas.size() + " tugas).");
                } catch (Exception ex) {
                    setStatusMessage("Gagal memuat data.");
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Terjadi kesalahan saat membaca database: " + ex.getMessage(),
                            "Kesalahan Database",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private static class DataSnapshot {
        final List<Kategori> kategori;
        final List<Tugas> tugas;
        final List<Transaksi> transaksi;

        DataSnapshot(List<Kategori> kategori, List<Tugas> tugas, List<Transaksi> transaksi) {
            this.kategori = kategori;
            this.tugas = tugas;
            this.transaksi = transaksi;
        }
    }
}
