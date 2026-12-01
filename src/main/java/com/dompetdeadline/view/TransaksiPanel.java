package com.dompetdeadline.view;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.service.KeuanganService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TransaksiPanel extends JPanel {
    private final TransaksiRepository transaksiRepository;
    private final KategoriRepository kategoriRepository;
    private final KeuanganService keuanganService;
    private final Runnable onDataChanged;
    private final java.util.function.Consumer<String> onStatusMessage;

    private final JTextField txtTanggal;
    private final JComboBox<JenisTransaksi> comboJenis;
    private final JComboBox<Kategori> comboKategori;
    private final JButton btnTambahKategori;
    private final JTextField txtJumlah;
    private final JComboBox<Tugas> comboTugasTerkait;
    private final JTextField txtCatatan;

    private final JButton btnSimpan;
    private final JButton btnUbah;
    private final JButton btnHapus;
    private final JButton btnReset;
    private final JButton btnEksporCsv;

    private final DefaultTableModel tableModel;
    private final JTable tableTransaksi;

    private List<Kategori> daftarKategori = new ArrayList<>();
    private List<Transaksi> daftarTransaksi = new ArrayList<>();
    private Integer selectedTransaksiId = null;

    public TransaksiPanel(TransaksiRepository transaksiRepository,
                          KategoriRepository kategoriRepository,
                          KeuanganService keuanganService,
                          Runnable onDataChanged,
                          java.util.function.Consumer<String> onStatusMessage) {
        this.transaksiRepository = transaksiRepository;
        this.kategoriRepository = kategoriRepository;
        this.keuanganService = keuanganService;
        this.onDataChanged = onDataChanged;
        this.onStatusMessage = onStatusMessage;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel Form Input
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Form Pencatatan Transaksi",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Baris 0: Tanggal & Jenis
        JLabel lblTanggal = new JLabel("Tanggal (YYYY-MM-DD):");
        txtTanggal = new JTextField(LocalDate.now().toString(), 14);
        lblTanggal.setLabelFor(txtTanggal);

        JLabel lblJenis = new JLabel("Jenis Transaksi:");
        comboJenis = new JComboBox<>(JenisTransaksi.values());
        lblJenis.setLabelFor(comboJenis);
        comboJenis.addActionListener(e -> perbaruiPilihanKategori());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(lblTanggal, gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        panelForm.add(txtTanggal, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelForm.add(lblJenis, gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        panelForm.add(comboJenis, gbc);

        // Baris 1: Kategori (+ Tambah Kategori) & Jumlah
        JLabel lblKategori = new JLabel("Kategori:");
        JPanel panelKategoriInput = new JPanel(new BorderLayout(6, 0));
        comboKategori = new JComboBox<>();
        lblKategori.setLabelFor(comboKategori);
        btnTambahKategori = new JButton("+ Kategori");
        btnTambahKategori.addActionListener(e -> tampilkanDialogTambahKategori());
        panelKategoriInput.add(comboKategori, BorderLayout.CENTER);
        panelKategoriInput.add(btnTambahKategori, BorderLayout.EAST);

        JLabel lblJumlah = new JLabel("Jumlah (Rp):");
        txtJumlah = new JTextField(14);
        lblJumlah.setLabelFor(txtJumlah);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(lblKategori, gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        panelForm.add(panelKategoriInput, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelForm.add(lblJumlah, gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        panelForm.add(txtJumlah, gbc);

        // Baris 2: Tugas Terkait & Catatan
        JLabel lblTugas = new JLabel("Tugas Terkait (Opsional):");
        comboTugasTerkait = new JComboBox<>();
        lblTugas.setLabelFor(comboTugasTerkait);

        JLabel lblCatatan = new JLabel("Catatan:");
        txtCatatan = new JTextField(20);
        lblCatatan.setLabelFor(txtCatatan);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelForm.add(lblTugas, gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        panelForm.add(comboTugasTerkait, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelForm.add(lblCatatan, gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        panelForm.add(txtCatatan, gbc);

        // Baris 3: Tombol Aksi
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btnSimpan = new JButton("Simpan");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Bersihkan Form");
        btnEksporCsv = new JButton("Ekspor CSV");

        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);

        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnUbah.addActionListener(e -> ubahTransaksi());
        btnHapus.addActionListener(e -> hapusTransaksi());
        btnReset.addActionListener(e -> resetForm());
        btnEksporCsv.addActionListener(e -> eksporCsv());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);
        panelTombol.add(btnEksporCsv);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        panelForm.add(panelTombol, gbc);

        add(panelForm, BorderLayout.NORTH);

        // Tabel Transaksi dengan Fitur Pengurutan (Sorting)
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Tanggal", "Kategori", "Jenis", "Jumlah (Rp)", "Tugas Terkait", "Catatan"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4) return Long.class;
                return String.class;
            }
        };

        tableTransaksi = new JTable(tableModel);
        tableTransaksi.setRowHeight(25);
        tableTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableTransaksi.getTableHeader().setReorderingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        sorter.setComparator(4, Comparator.naturalOrder());
        tableTransaksi.setRowSorter(sorter);

        // Format tampilan kolom Jumlah (Rp) tetap rapi saat diurutkan berdasarkan Long
        tableTransaksi.getColumnModel().getColumn(4).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(FormatUtil.formatRupiah((Long) value));
            label.setOpaque(true);
            label.setBorder(new EmptyBorder(0, 6, 0, 6));
            label.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            label.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
            return label;
        });

        tableTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tableTransaksi);
        scrollTabel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Daftar Transaksi (Klik header kolom untuk mengurutkan)",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)
        ));
        add(scrollTabel, BorderLayout.CENTER);
    }

    public JButton getPrimaryButton() {
        return selectedTransaksiId == null ? btnSimpan : btnUbah;
    }

    public void perbaruiData(List<Transaksi> daftarTransaksi, List<Kategori> daftarKategori, List<Tugas> daftarTugas) {
        this.daftarTransaksi = daftarTransaksi;
        this.daftarKategori = daftarKategori;

        perbaruiPilihanKategori();

        comboTugasTerkait.removeAllItems();
        Tugas opsiKosong = new Tugas();
        opsiKosong.setId(0);
        opsiKosong.setJudul("— Tidak ada tugas terkait —");
        comboTugasTerkait.addItem(opsiKosong);
        for (Tugas t : daftarTugas) {
            comboTugasTerkait.addItem(t);
        }

        tableModel.setRowCount(0);
        for (Transaksi tr : daftarTransaksi) {
            tableModel.addRow(new Object[]{
                    tr.getId(),
                    tr.getTanggal().toString(),
                    tr.getNamaKategori(),
                    tr.getJenisTransaksi().getLabel(),
                    tr.getJumlah(),
                    tr.getJudulTugas() == null ? "-" : tr.getJudulTugas(),
                    tr.getCatatan() == null ? "" : tr.getCatatan()
            });
        }
    }

    private void perbaruiPilihanKategori() {
        JenisTransaksi jenisTerpilih = (JenisTransaksi) comboJenis.getSelectedItem();
        comboKategori.removeAllItems();
        for (Kategori k : daftarKategori) {
            if (k.getJenis() == jenisTerpilih) {
                comboKategori.addItem(k);
            }
        }
        boolean adaTugas = jenisTerpilih == JenisTransaksi.PENGELUARAN;
        comboTugasTerkait.setEnabled(adaTugas);
        if (!adaTugas && comboTugasTerkait.getItemCount() > 0) {
            comboTugasTerkait.setSelectedIndex(0);
        }
    }

    private void isiFormDariBarisTerpilih() {
        int viewRow = tableTransaksi.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tableTransaksi.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);

        Transaksi terpilih = daftarTransaksi.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
        if (terpilih == null) {
            return;
        }

        selectedTransaksiId = terpilih.getId();
        txtTanggal.setText(terpilih.getTanggal().toString());
        comboJenis.setSelectedItem(terpilih.getJenisTransaksi());
        perbaruiPilihanKategori();

        for (int i = 0; i < comboKategori.getItemCount(); i++) {
            if (comboKategori.getItemAt(i).getId() == terpilih.getKategoriId()) {
                comboKategori.setSelectedIndex(i);
                break;
            }
        }

        txtJumlah.setText(String.valueOf(terpilih.getJumlah()));
        txtCatatan.setText(terpilih.getCatatan() == null ? "" : terpilih.getCatatan());

        comboTugasTerkait.setSelectedIndex(0);
        if (terpilih.getTugasId() != null) {
            for (int i = 0; i < comboTugasTerkait.getItemCount(); i++) {
                if (comboTugasTerkait.getItemAt(i).getId() == terpilih.getTugasId()) {
                    comboTugasTerkait.setSelectedIndex(i);
                    break;
                }
            }
        }

        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void simpanTransaksi() {
        try {
            Transaksi baru = keuanganService.validasiDanBuatTransaksi(
                    txtTanggal.getText(),
                    txtJumlah.getText(),
                    (Kategori) comboKategori.getSelectedItem(),
                    (Tugas) comboTugasTerkait.getSelectedItem(),
                    txtCatatan.getText()
            );

            setTombolAktif(false);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    transaksiRepository.insert(baru);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        resetForm();
                        onStatusMessage.accept("Transaksi berhasil disimpan.");
                        onDataChanged.run();
                    } catch (Exception ex) {
                        tampilkanError("Gagal menyimpan transaksi: " + ex.getMessage());
                    } finally {
                        setTombolAktif(true);
                    }
                }
            }.execute();
        } catch (IllegalArgumentException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void ubahTransaksi() {
        if (selectedTransaksiId == null) {
            tampilkanError("Pilih baris transaksi pada tabel yang ingin diubah terlebih dahulu.");
            return;
        }
        try {
            Transaksi diperbarui = keuanganService.validasiDanBuatTransaksi(
                    txtTanggal.getText(),
                    txtJumlah.getText(),
                    (Kategori) comboKategori.getSelectedItem(),
                    (Tugas) comboTugasTerkait.getSelectedItem(),
                    txtCatatan.getText()
            );
            diperbarui.setId(selectedTransaksiId);

            setTombolAktif(false);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    transaksiRepository.update(diperbarui);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        resetForm();
                        onStatusMessage.accept("Perubahan transaksi berhasil disimpan.");
                        onDataChanged.run();
                    } catch (Exception ex) {
                        tampilkanError("Gagal mengubah transaksi: " + ex.getMessage());
                    } finally {
                        setTombolAktif(true);
                    }
                }
            }.execute();
        } catch (IllegalArgumentException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void hapusTransaksi() {
        if (selectedTransaksiId == null) {
            tampilkanError("Pilih transaksi yang akan dihapus pada tabel.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus transaksi ini? Tindakan ini tidak dapat dibatalkan.",
                "Konfirmasi Hapus Transaksi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        final int idTarget = selectedTransaksiId;
        setTombolAktif(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                transaksiRepository.delete(idTarget);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    resetForm();
                    onStatusMessage.accept("Transaksi berhasil dihapus.");
                    onDataChanged.run();
                } catch (Exception ex) {
                    tampilkanError("Gagal menghapus transaksi: " + ex.getMessage());
                } finally {
                    setTombolAktif(true);
                }
            }
        }.execute();
    }

    private void tampilkanDialogTambahKategori() {
        JTextField txtNamaKategori = new JTextField(18);
        JComboBox<JenisTransaksi> cbJenisKategori = new JComboBox<>(JenisTransaksi.values());
        cbJenisKategori.setSelectedItem(comboJenis.getSelectedItem());

        JPanel panelDialog = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblNama = new JLabel("Nama Kategori:");
        lblNama.setLabelFor(txtNamaKategori);
        JLabel lblJenis = new JLabel("Jenis:");
        lblJenis.setLabelFor(cbJenisKategori);

        gbc.gridx = 0; gbc.gridy = 0;
        panelDialog.add(lblNama, gbc);
        gbc.gridx = 1;
        panelDialog.add(txtNamaKategori, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panelDialog.add(lblJenis, gbc);
        gbc.gridx = 1;
        panelDialog.add(cbJenisKategori, gbc);

        int hasil = JOptionPane.showConfirmDialog(
                this,
                panelDialog,
                "Tambah Kategori Baru",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String nama = txtNamaKategori.getText().trim();
        JenisTransaksi jenis = (JenisTransaksi) cbJenisKategori.getSelectedItem();
        if (nama.isEmpty()) {
            tampilkanError("Nama kategori tidak boleh kosong. Masukkan nama seperti 'Hiburan' atau 'Bonus'.");
            return;
        }

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                if (kategoriRepository.exists(nama, jenis)) {
                    return false;
                }
                kategoriRepository.insert(new Kategori(nama, jenis));
                return true;
            }

            @Override
            protected void done() {
                try {
                    boolean berhasil = get();
                    if (!berhasil) {
                        tampilkanError("Kategori '" + nama + "' pada jenis " + jenis.getLabel() + " sudah terdaftar.");
                    } else {
                        onStatusMessage.accept("Kategori '" + nama + "' berhasil ditambahkan.");
                        onDataChanged.run();
                    }
                } catch (Exception ex) {
                    tampilkanError("Gagal menambah kategori: " + ex.getMessage());
                }
            }
        }.execute();
    }

    public void eksporCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan Transaksi (CSV)");
        fileChooser.setSelectedFile(new File("transaksi_dompet_deadline.csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));

        int pilihan = fileChooser.showSaveDialog(this);
        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File fileDipilih = fileChooser.getSelectedFile();
        if (!fileDipilih.getName().toLowerCase().endsWith(".csv")) {
            fileDipilih = new File(fileDipilih.getAbsolutePath() + ".csv");
        }

        final File targetFile = fileDipilih;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                keuanganService.eksporKeCsv(daftarTransaksi, targetFile);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    onStatusMessage.accept("Data berhasil diekspor ke: " + targetFile.getAbsolutePath());
                    JOptionPane.showMessageDialog(
                            TransaksiPanel.this,
                            "Berhasil mengekspor " + daftarTransaksi.size() + " transaksi ke:\n" + targetFile.getAbsolutePath(),
                            "Ekspor CSV Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (Exception ex) {
                    tampilkanError("Gagal mengekspor CSV: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void resetForm() {
        selectedTransaksiId = null;
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        txtCatatan.setText("");
        if (comboTugasTerkait.getItemCount() > 0) {
            comboTugasTerkait.setSelectedIndex(0);
        }
        tableTransaksi.clearSelection();
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void setTombolAktif(boolean aktif) {
        btnSimpan.setEnabled(aktif && selectedTransaksiId == null);
        btnUbah.setEnabled(aktif && selectedTransaksiId != null);
        btnHapus.setEnabled(aktif && selectedTransaksiId != null);
        btnReset.setEnabled(aktif);
        btnEksporCsv.setEnabled(aktif);
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Input", JOptionPane.ERROR_MESSAGE);
    }
}