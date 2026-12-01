package com.dompetdeadline.view;

import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.TugasService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class TugasPanel extends JPanel {
    private final TugasRepository tugasRepository;
    private final TugasService tugasService;
    private final Runnable onDataChanged;
    private final Consumer<Integer> onTaskDeadlineUpdated;
    private final Consumer<String> onStatusMessage;

    private final JTextField txtJudul;
    private final JTextField txtMataKuliah;
    private final JTextField txtTenggat;
    private final JComboBox<Prioritas> comboPrioritas;

    private final JButton btnSimpan;
    private final JButton btnUbah;
    private final JButton btnTandaiSelesai;
    private final JButton btnHapus;
    private final JButton btnReset;

    private final DefaultTableModel tableModel;
    private final JTable tableTugas;

    private List<Tugas> daftarTugas = new ArrayList<>();
    private Tugas selectedTugas = null;

    public TugasPanel(TugasRepository tugasRepository,
                      TugasService tugasService,
                      Runnable onDataChanged,
                      Consumer<Integer> onTaskDeadlineUpdated,
                      Consumer<String> onStatusMessage) {
        this.tugasRepository = tugasRepository;
        this.tugasService = tugasService;
        this.onDataChanged = onDataChanged;
        this.onTaskDeadlineUpdated = onTaskDeadlineUpdated;
        this.onStatusMessage = onStatusMessage;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel Form Tugas
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Form Manajemen Tugas Kuliah",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblJudul = new JLabel("Judul Tugas:");
        txtJudul = new JTextField(20);
        lblJudul.setLabelFor(txtJudul);

        JLabel lblMataKuliah = new JLabel("Mata Kuliah:");
        txtMataKuliah = new JTextField(16);
        lblMataKuliah.setLabelFor(txtMataKuliah);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(lblJudul, gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        panelForm.add(txtJudul, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelForm.add(lblMataKuliah, gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        panelForm.add(txtMataKuliah, gbc);

        JLabel lblTenggat = new JLabel("Tenggat (YYYY-MM-DD HH:mm):");
        txtTenggat = new JTextField(LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).format(TugasService.FORMAT_TENGGAT), 16);
        lblTenggat.setLabelFor(txtTenggat);

        JLabel lblPrioritas = new JLabel("Prioritas:");
        comboPrioritas = new JComboBox<>(Prioritas.values());
        lblPrioritas.setLabelFor(comboPrioritas);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(lblTenggat, gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        panelForm.add(txtTenggat, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panelForm.add(lblPrioritas, gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        panelForm.add(comboPrioritas, gbc);

        // Tombol aksi dengan kata kerja jelas
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btnSimpan = new JButton("Simpan");
        btnUbah = new JButton("Ubah");
        btnTandaiSelesai = new JButton("Tandai Selesai");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Bersihkan Form");

        btnUbah.setEnabled(false);
        btnTandaiSelesai.setEnabled(false);
        btnHapus.setEnabled(false);

        btnSimpan.addActionListener(e -> simpanTugas());
        btnUbah.addActionListener(e -> ubahTugas());
        btnTandaiSelesai.addActionListener(e -> toggleSelesaiTugas());
        btnHapus.addActionListener(e -> hapusTugas());
        btnReset.addActionListener(e -> resetForm());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnTandaiSelesai);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        panelForm.add(panelTombol, gbc);

        add(panelForm, BorderLayout.NORTH);

        // Tabel Tugas menampilkan Total Biaya tiap tugas
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya (Rp)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 6) return Long.class;
                return String.class;
            }
        };

        tableTugas = new JTable(tableModel);
        tableTugas.setRowHeight(25);
        tableTugas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableTugas.getTableHeader().setReorderingAllowed(false);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        sorter.setComparator(6, Comparator.naturalOrder());
        tableTugas.setRowSorter(sorter);

        tableTugas.getColumnModel().getColumn(6).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(FormatUtil.formatRupiah((Long) value));
            label.setOpaque(true);
            label.setBorder(new EmptyBorder(0, 6, 0, 6));
            label.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            label.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
            return label;
        });

        tableTugas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tableTugas);
        scrollTabel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Daftar Tugas Kuliah & Akumulasi Biaya",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)
        ));
        add(scrollTabel, BorderLayout.CENTER);
    }

    public JButton getPrimaryButton() {
        return selectedTugas == null ? btnSimpan : btnUbah;
    }

    public void perbaruiData(List<Tugas> daftarTugas) {
        this.daftarTugas = daftarTugas;
        tableModel.setRowCount(0);
        for (Tugas t : daftarTugas) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getJudul(),
                    t.getMataKuliah(),
                    t.getTenggat().format(TugasService.FORMAT_TENGGAT),
                    t.getPrioritas().getLabel(),
                    t.isSelesai() ? "Selesai" : "Belum Selesai",
                    t.getTotalBiaya()
            });
        }
    }

    private void isiFormDariBarisTerpilih() {
        int viewRow = tableTugas.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tableTugas.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);

        Tugas terpilih = daftarTugas.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
        if (terpilih == null) {
            return;
        }

        selectedTugas = terpilih;
        txtJudul.setText(terpilih.getJudul());
        txtMataKuliah.setText(terpilih.getMataKuliah());
        txtTenggat.setText(terpilih.getTenggat().format(TugasService.FORMAT_TENGGAT));
        comboPrioritas.setSelectedItem(terpilih.getPrioritas());

        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnTandaiSelesai.setEnabled(true);
        btnTandaiSelesai.setText(terpilih.isSelesai() ? "Tandai Belum Selesai" : "Tandai Selesai");
        btnHapus.setEnabled(true);
    }

    private void simpanTugas() {
        try {
            Tugas baru = tugasService.validasiDanBuatTugas(
                    txtJudul.getText(),
                    txtMataKuliah.getText(),
                    txtTenggat.getText(),
                    (Prioritas) comboPrioritas.getSelectedItem()
            );

            setTombolAktif(false);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    tugasRepository.insert(baru);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        resetForm();
                        onStatusMessage.accept("Tugas '" + baru.getJudul() + "' berhasil ditambahkan.");
                        onDataChanged.run();
                    } catch (Exception ex) {
                        tampilkanError("Gagal menyimpan tugas: " + ex.getMessage());
                    } finally {
                        setTombolAktif(true);
                    }
                }
            }.execute();
        } catch (IllegalArgumentException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void ubahTugas() {
        if (selectedTugas == null) {
            tampilkanError("Pilih tugas pada tabel yang ingin diubah.");
            return;
        }
        try {
            Tugas diperbarui = tugasService.validasiDanBuatTugas(
                    txtJudul.getText(),
                    txtMataKuliah.getText(),
                    txtTenggat.getText(),
                    (Prioritas) comboPrioritas.getSelectedItem()
            );
            diperbarui.setId(selectedTugas.getId());
            diperbarui.setSelesai(selectedTugas.isSelesai());

            final int idTugas = selectedTugas.getId();
            setTombolAktif(false);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    tugasRepository.update(diperbarui);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        onTaskDeadlineUpdated.accept(idTugas);
                        resetForm();
                        onStatusMessage.accept("Data tugas berhasil diperbarui.");
                        onDataChanged.run();
                    } catch (Exception ex) {
                        tampilkanError("Gagal memperbarui tugas: " + ex.getMessage());
                    } finally {
                        setTombolAktif(true);
                    }
                }
            }.execute();
        } catch (IllegalArgumentException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void toggleSelesaiTugas() {
        if (selectedTugas == null) {
            tampilkanError("Pilih tugas pada tabel terlebih dahulu.");
            return;
        }
        final int idTarget = selectedTugas.getId();
        final boolean statusBaru = !selectedTugas.isSelesai();
        final String judul = selectedTugas.getJudul();

        setTombolAktif(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                tugasRepository.updateStatusSelesai(idTarget, statusBaru);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    resetForm();
                    onStatusMessage.accept("Tugas '" + judul + "' ditandai " + (statusBaru ? "Selesai." : "Belum Selesai."));
                    onDataChanged.run();
                } catch (Exception ex) {
                    tampilkanError("Gagal mengubah status tugas: " + ex.getMessage());
                } finally {
                    setTombolAktif(true);
                }
            }
        }.execute();
    }

    private void hapusTugas() {
        if (selectedTugas == null) {
            tampilkanError("Pilih tugas yang akan dihapus pada tabel.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus tugas '" + selectedTugas.getJudul() + "'?\n" +
                "Riwayat transaksi yang pernah tertaut ke tugas ini akan tetap tersimpan tanpa tautan tugas.",
                "Konfirmasi Hapus Tugas",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        final int idTarget = selectedTugas.getId();
        setTombolAktif(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                tugasRepository.delete(idTarget);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    resetForm();
                    onStatusMessage.accept("Tugas berhasil dihapus.");
                    onDataChanged.run();
                } catch (Exception ex) {
                    tampilkanError("Gagal menghapus tugas: " + ex.getMessage());
                } finally {
                    setTombolAktif(true);
                }
            }
        }.execute();
    }

    private void resetForm() {
        selectedTugas = null;
        txtJudul.setText("");
        txtMataKuliah.setText("");
        txtTenggat.setText(LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).format(TugasService.FORMAT_TENGGAT));
        comboPrioritas.setSelectedIndex(0);
        tableTugas.clearSelection();

        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnTandaiSelesai.setEnabled(false);
        btnTandaiSelesai.setText("Tandai Selesai");
        btnHapus.setEnabled(false);
    }

    private void setTombolAktif(boolean aktif) {
        btnSimpan.setEnabled(aktif && selectedTugas == null);
        btnUbah.setEnabled(aktif && selectedTugas != null);
        btnTandaiSelesai.setEnabled(aktif && selectedTugas != null);
        btnHapus.setEnabled(aktif && selectedTugas != null);
        btnReset.setEnabled(aktif);
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Input", JOptionPane.ERROR_MESSAGE);
    }
}
