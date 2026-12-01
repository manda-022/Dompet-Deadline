package com.dompetdeadline.view;

import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.KeuanganService;
import com.dompetdeadline.service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class DashboardPanel extends JPanel {
    private final KeuanganService keuanganService;
    private final TugasService tugasService;

    private final JLabel lblSisaUang;
    private final JLabel lblKeteranganBulan;
    private final JLabel lblTotalBiayaTugasAktif;
    private final JLabel lblJumlahTugasAktif;

    private final DefaultTableModel modelTenggatTerdekat;
    private final JComboBox<String> comboBulanGrafik;
    private final GrafikBatangPanel grafikBatangPanel;

    private List<Transaksi> cacheTransaksi = Collections.emptyList();
    private List<Tugas> cacheTugas = Collections.emptyList();
    private List<YearMonth> daftarBulanTersedia = Collections.emptyList();
    private boolean sedangMemuatCombo = false;

    public DashboardPanel(KeuanganService keuanganService, TugasService tugasService) {
        this.keuanganService = keuanganService;
        this.tugasService = tugasService;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel Ringkasan Atas (3 Kartu)
        JPanel panelKartu = new JPanel(new GridLayout(1, 3, 12, 0));

        lblSisaUang = new JLabel("Rp 0", SwingConstants.LEFT);
        lblKeteranganBulan = new JLabel("Bulan berjalan", SwingConstants.LEFT);
        panelKartu.add(buatKartuRingkasan("Sisa Uang Bulan Berjalan", lblSisaUang, lblKeteranganBulan, new Color(239, 246, 255), new Color(30, 64, 175)));

        lblTotalBiayaTugasAktif = new JLabel("Rp 0", SwingConstants.LEFT);
        JLabel lblSubBiaya = new JLabel("Akumulasi pengeluaran tugas belum selesai", SwingConstants.LEFT);
        panelKartu.add(buatKartuRingkasan("Total Biaya Tugas Aktif", lblTotalBiayaTugasAktif, lblSubBiaya, new Color(254, 243, 199), new Color(146, 64, 14)));

        lblJumlahTugasAktif = new JLabel("0 Tugas", SwingConstants.LEFT);
        JLabel lblSubTugas = new JLabel("Tugas aktif yang perlu dikerjakan", SwingConstants.LEFT);
        panelKartu.add(buatKartuRingkasan("Status Tugas Kuliah", lblJumlahTugasAktif, lblSubTugas, new Color(236, 253, 245), new Color(6, 95, 70)));

        add(panelKartu, BorderLayout.NORTH);

        // Panel Tengah (Kiri: 3 Tenggat Terdekat, Kanan: Grafik Batang)
        JPanel panelTengah = new JPanel(new GridLayout(1, 2, 12, 0));

        // Kiri: Tabel 3 Tenggat Terdekat
        JPanel panelTenggat = new JPanel(new BorderLayout(8, 8));
        panelTenggat.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "3 Tenggat Terdekat (Belum Selesai)",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)
        ));

        modelTenggatTerdekat = new DefaultTableModel(
                new Object[]{"Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas", "Total Biaya"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelTenggat = new JTable(modelTenggatTerdekat);
        tabelTenggat.setRowHeight(26);
        tabelTenggat.getTableHeader().setReorderingAllowed(false);
        panelTenggat.add(new JScrollPane(tabelTenggat), BorderLayout.CENTER);

        // Kanan: Grafik Pengeluaran per Kategori
        JPanel panelGrafik = new JPanel(new BorderLayout(8, 8));
        panelGrafik.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Grafik Pengeluaran per Kategori",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)
        ));

        JPanel panelFilterBulan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JLabel lblPilihBulan = new JLabel("Pilih Bulan:");
        comboBulanGrafik = new JComboBox<>();
        lblPilihBulan.setLabelFor(comboBulanGrafik);
        comboBulanGrafik.addActionListener(e -> {
            if (!sedangMemuatCombo) {
                perbaruiGrafikBulanTerpilih();
            }
        });
        panelFilterBulan.add(lblPilihBulan);
        panelFilterBulan.add(comboBulanGrafik);

        grafikBatangPanel = new GrafikBatangPanel();
        panelGrafik.add(panelFilterBulan, BorderLayout.NORTH);
        panelGrafik.add(grafikBatangPanel, BorderLayout.CENTER);

        panelTengah.add(panelTenggat);
        panelTengah.add(panelGrafik);
        add(panelTengah, BorderLayout.CENTER);
    }

    private JPanel buatKartuRingkasan(String judul, JLabel lblNilai, JLabel lblSub, Color warnaLatar, Color warnaAksen) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(warnaLatar);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warnaAksen.brighter(), 1),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblJudul.setForeground(warnaAksen);

        lblNilai.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblNilai.setForeground(new Color(17, 24, 39));

        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(75, 85, 99));

        card.add(lblJudul, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    public void perbaruiData(List<Transaksi> daftarTransaksi, List<Tugas> daftarTugas) {
        this.cacheTransaksi = daftarTransaksi;
        this.cacheTugas = daftarTugas;

        YearMonth bulanSekarang = YearMonth.now();
        long sisaUang = keuanganService.hitungSisaUangBulan(daftarTransaksi, bulanSekarang);
        long pemasukan = keuanganService.hitungTotalPemasukanBulan(daftarTransaksi, bulanSekarang);
        long pengeluaran = keuanganService.hitungTotalPengeluaranBulan(daftarTransaksi, bulanSekarang);

        lblSisaUang.setText(FormatUtil.formatRupiah(sisaUang));
        lblSisaUang.setForeground(sisaUang < 0 ? new Color(185, 28, 28) : new Color(17, 24, 39));
        lblKeteranganBulan.setText(FormatUtil.formatBulan(bulanSekarang) + " (Masuk: " +
                FormatUtil.formatRingkasRupiah(pemasukan) + " | Keluar: " +
                FormatUtil.formatRingkasRupiah(pengeluaran) + ")");

        long totalBiayaAktif = keuanganService.hitungTotalBiayaTugasAktif(daftarTugas);
        lblTotalBiayaTugasAktif.setText(FormatUtil.formatRupiah(totalBiayaAktif));

        long jumlahAktif = daftarTugas.stream().filter(t -> !t.isSelesai()).count();
        lblJumlahTugasAktif.setText(jumlahAktif + " Tugas Aktif");

        // Isi tabel 3 tenggat terdekat
        modelTenggatTerdekat.setRowCount(0);
        List<Tugas> terdekat = tugasService.ambilTigaTenggatTerdekat(daftarTugas);
        for (Tugas t : terdekat) {
            modelTenggatTerdekat.addRow(new Object[]{
                    t.getJudul(),
                    t.getMataKuliah(),
                    t.getTenggat().format(TugasService.FORMAT_TENGGAT),
                    t.getPrioritas().getLabel(),
                    FormatUtil.formatRupiah(t.getTotalBiaya())
            });
        }

        // Perbarui pilihan bulan pada grafik
        Set<YearMonth> setBulan = new TreeSet<>(Collections.reverseOrder());
        setBulan.add(bulanSekarang);
        for (Transaksi tr : daftarTransaksi) {
            setBulan.add(YearMonth.from(tr.getTanggal()));
        }

        int indexSebelumnya = comboBulanGrafik.getSelectedIndex();
        sedangMemuatCombo = true;
        comboBulanGrafik.removeAllItems();
        daftarBulanTersedia = new ArrayList<>(setBulan);
        for (YearMonth ym : daftarBulanTersedia) {
            comboBulanGrafik.addItem(FormatUtil.formatBulan(ym));
        }
        if (indexSebelumnya >= 0 && indexSebelumnya < daftarBulanTersedia.size()) {
            comboBulanGrafik.setSelectedIndex(indexSebelumnya);
        } else if (!daftarBulanTersedia.isEmpty()) {
            comboBulanGrafik.setSelectedIndex(0);
        }
        sedangMemuatCombo = false;

        perbaruiGrafikBulanTerpilih();
    }

    private void perbaruiGrafikBulanTerpilih() {
        int idx = comboBulanGrafik.getSelectedIndex();
        YearMonth bulanTerpilih = (idx >= 0 && idx < daftarBulanTersedia.size())
                ? daftarBulanTersedia.get(idx)
                : YearMonth.now();
        grafikBatangPanel.setDataPengeluaran(
                keuanganService.hitungPengeluaranPerKategori(cacheTransaksi, bulanTerpilih)
        );
    }
}
