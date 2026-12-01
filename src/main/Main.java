package com.dompetdeadline;

import com.dompetdeadline.repository.DatabaseManager;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.view.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            DatabaseManager dbManager = new DatabaseManager();
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    dbManager.initDatabase();
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        KategoriRepository kategoriRepo = new KategoriRepository(dbManager);
                        TugasRepository tugasRepo = new TugasRepository(dbManager);
                        TransaksiRepository transaksiRepo = new TransaksiRepository(dbManager);

                        MainFrame frame = new MainFrame(kategoriRepo, tugasRepo, transaksiRepo);
                        frame.setVisible(true);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                null,
                                "Gagal menginisialisasi database SQLite: " + ex.getMessage(),
                                "Kesalahan Startup",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }.execute();
        });
    }
}
