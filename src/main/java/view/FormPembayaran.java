package view;

import dao.PembayaranDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Pembayaran;
import model.PendaftaranItem;
import report.ReportService;

/**
 * Halaman Transaksi Pembayaran.
 * UAS II: tombol "Cetak Kuitansi" mencetak kuitansi SATU pembayaran
 * yang dipilih pada JTable (id_pembayaran dikirim ke Jasper).
 */
public class FormPembayaran extends JFrame {

    private static final Color BLUE = new Color(13, 94, 255);
    private static final String[] METODE = {"TUNAI", "TRANSFER", "QRIS"};
    private static final String[] STATUS = {"MENUNGGU", "LUNAS"};

    private final PembayaranDAO dao = new PembayaranDAO();

    private JComboBox<PendaftaranItem> cmbPendaftaran;
    private JTextField txtTanggal;
    private JTextField txtNominal;
    private JComboBox<String> cmbMetode;
    private JComboBox<String> cmbStatus;

    private JTextField txtCari;
    private JTextField txtAwal;
    private JTextField txtAkhir;

    private JTable tabel;
    private DefaultTableModel modelTabel;

    private int idTerpilih = -1;

    public FormPembayaran() {
        initComponents();
        setLocationRelativeTo(null);
        muatPendaftaran();
        muatData(null);
        resetForm();
    }

    private void initComponents() {
        setTitle("Transaksi Pembayaran - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(900, 560));
        setLayout(new BorderLayout());

        // ===== Header biru =====
        JLabel lblJudul = new JLabel("Transaksi Pembayaran", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblJudul.setForeground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        header.add(lblJudul, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ===== Isi =====
        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelTabel(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Form Pembayaran"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;

        cmbPendaftaran = new JComboBox<>();
        txtTanggal = new JTextField();
        txtNominal = new JTextField();
        cmbMetode = new JComboBox<>(METODE);
        cmbStatus = new JComboBox<>(STATUS);

        tambahBaris(panel, c, 0, "Pendaftar", cmbPendaftaran);
        tambahBaris(panel, c, 1, "Tanggal Bayar (yyyy-MM-dd)", txtTanggal);
        tambahBaris(panel, c, 2, "Nominal", txtNominal);
        tambahBaris(panel, c, 3, "Metode", cmbMetode);
        tambahBaris(panel, c, 4, "Status", cmbStatus);

        JButton btnSimpan = tombol("Simpan", new Color(66, 165, 245));
        JButton btnUbah = tombol("Ubah", new Color(13, 110, 253));
        JButton btnHapus = tombol("Hapus", new Color(250, 112, 96));
        JButton btnReset = tombol("Reset", new Color(108, 130, 160));
        JButton btnCetakSemua = tombol("Cetak Semua", new Color(0, 191, 150));
        JButton btnCetakKuitansi = tombol("Cetak Kuitansi", new Color(0, 191, 150));

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCetakSemua.addActionListener(e -> ReportService.cetakSemuaPembayaran());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansi());

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        tombolPanel.add(btnSimpan);
        tombolPanel.add(btnUbah);
        tombolPanel.add(btnHapus);
        tombolPanel.add(btnReset);
        tombolPanel.add(btnCetakSemua);
        tombolPanel.add(btnCetakKuitansi);

        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(tombolPanel, c);
        return panel;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints c, int baris, String label, JComponent input) {
        c.gridy = baris;
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(180, 24));
        panel.add(lbl, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(input, c);
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 14, 28));
        return b;
    }

    private JPanel buatPanelTabel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Data Pembayaran"));

        // Baris pencarian + periode cetak
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        txtCari = new JTextField(16);
        JButton btnCari = tombol("Cari", new Color(0, 191, 150));
        btnCari.addActionListener(e -> cari());
        txtCari.addActionListener(e -> cari());

        String hariIni = new java.sql.Date(System.currentTimeMillis()).toString();
        txtAwal = new JTextField(hariIni, 8);
        txtAkhir = new JTextField(hariIni, 8);
        JButton btnPeriode = tombol("Cetak Periode", new Color(0, 191, 150));
        btnPeriode.addActionListener(e -> cetakPeriode());

        atas.add(new JLabel("Cari"));
        atas.add(txtCari);
        atas.add(btnCari);
        atas.add(new JLabel("  Awal"));
        atas.add(txtAwal);
        atas.add(new JLabel("Akhir"));
        atas.add(txtAkhir);
        atas.add(btnPeriode);
        panel.add(atas, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new Object[]{"ID", "Pendaftaran", "Peserta", "Kelas", "Tanggal", "Nominal", "Metode", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(22);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    // ========================= Data =========================

    private void muatPendaftaran() {
        try {
            cmbPendaftaran.removeAllItems();
            List<PendaftaranItem> items = dao.getPendaftaranItems();
            for (PendaftaranItem item : items) {
                cmbPendaftaran.addItem(item);
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("memuat data pendaftaran", ex);
        }
    }

    private void muatData(String keyword) {
        try {
            List<Pembayaran> list = (keyword == null || keyword.isEmpty())
                    ? dao.getAll() : dao.search(keyword);
            modelTabel.setRowCount(0);
            for (Pembayaran pb : list) {
                modelTabel.addRow(new Object[]{
                    pb.getIdPembayaran(),
                    pb.getIdPendaftaran(),
                    pb.getNamaPeserta(),
                    pb.getNamaKelas(),
                    pb.getTanggalBayar(),
                    pb.getNominal(),
                    pb.getMetode(),
                    pb.getStatus()
                });
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("memuat data pembayaran", ex);
        }
    }

    private void cari() {
        muatData(txtCari.getText().trim());
    }

    private void isiFormDariTabel() {
        int viewRow = tabel.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int row = tabel.convertRowIndexToModel(viewRow);
        idTerpilih = (Integer) modelTabel.getValueAt(row, 0);
        int idPendaftaran = (Integer) modelTabel.getValueAt(row, 1);

        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            if (cmbPendaftaran.getItemAt(i).getIdPendaftaran() == idPendaftaran) {
                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
        txtTanggal.setText(String.valueOf(modelTabel.getValueAt(row, 4)));
        txtNominal.setText(String.valueOf(modelTabel.getValueAt(row, 5)));
        cmbMetode.setSelectedItem(String.valueOf(modelTabel.getValueAt(row, 6)));
        cmbStatus.setSelectedItem(String.valueOf(modelTabel.getValueAt(row, 7)));
    }

    private void resetForm() {
        idTerpilih = -1;
        tabel.clearSelection();
        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }
        txtTanggal.setText(new java.sql.Date(System.currentTimeMillis()).toString());
        txtNominal.setText("");
        cmbMetode.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }

    // ===================== Validasi & CRUD =====================

    /** Membaca dan memvalidasi isi form. Mengembalikan null jika ada input yang salah. */
    private Pembayaran bacaForm() {
        PendaftaranItem item = (PendaftaranItem) cmbPendaftaran.getSelectedItem();
        if (item == null) {
            peringatan("Pilih data pendaftar terlebih dahulu.");
            return null;
        }

        java.sql.Date tanggal;
        try {
            tanggal = java.sql.Date.valueOf(txtTanggal.getText().trim());
        } catch (IllegalArgumentException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd (contoh: 2026-12-08).");
            txtTanggal.requestFocus();
            return null;
        }

        BigDecimal nominal;
        try {
            nominal = new BigDecimal(txtNominal.getText().trim());
        } catch (NumberFormatException ex) {
            peringatan("Nominal harus berupa angka (contoh: 500000).");
            txtNominal.requestFocus();
            return null;
        }
        if (nominal.signum() <= 0) {
            peringatan("Nominal harus lebih besar dari 0.");
            txtNominal.requestFocus();
            return null;
        }

        return new Pembayaran(
                item.getIdPendaftaran(),
                tanggal,
                nominal,
                (String) cmbMetode.getSelectedItem(),
                (String) cmbStatus.getSelectedItem());
    }

    private void simpan() {
        Pembayaran pb = bacaForm();
        if (pb == null) {
            return;
        }
        try {
            int idBaru = dao.insert(pb);
            if (idBaru >= 0) {
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan.");
                muatData(null);
                resetForm();
            } else {
                peringatan("Pembayaran gagal disimpan.");
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("menyimpan pembayaran", ex);
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            peringatan("Pilih data pembayaran pada tabel yang akan diubah.");
            return;
        }
        Pembayaran pb = bacaForm();
        if (pb == null) {
            return;
        }
        pb.setIdPembayaran(idTerpilih);
        try {
            if (dao.update(pb)) {
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil diubah.");
                muatData(null);
                resetForm();
            } else {
                peringatan("Data pembayaran tidak ditemukan / tidak berubah.");
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("mengubah pembayaran", ex);
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih data pembayaran pada tabel yang akan dihapus.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus pembayaran ID " + idTerpilih + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(idTerpilih)) {
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil dihapus.");
                muatData(null);
                resetForm();
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("menghapus pembayaran", ex);
        }
    }

    // ========================= Cetak =========================

    /**
     * UAS II: Pilih satu pembayaran di JTable -> ambil id_pembayaran ->
     * kirim ke JasperReports (P_ID_PEMBAYARAN) -> tampilkan kuitansi.
     */
    private void cetakKuitansi() {
        int viewRow = tabel.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu pembayaran pada tabel terlebih dahulu.",
                    "Cetak Kuitansi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tabel.convertRowIndexToModel(viewRow);
        Integer idPembayaran = (Integer) modelTabel.getValueAt(row, 0);
        ReportService.cetakKuitansi(idPembayaran);
    }

    private void cetakPeriode() {
        java.sql.Date awal;
        java.sql.Date akhir;
        try {
            awal = java.sql.Date.valueOf(txtAwal.getText().trim());
            akhir = java.sql.Date.valueOf(txtAkhir.getText().trim());
        } catch (IllegalArgumentException ex) {
            peringatan("Format tanggal Awal/Akhir harus yyyy-MM-dd.");
            return;
        }
        if (awal.after(akhir)) {
            peringatan("Tanggal awal tidak boleh setelah tanggal akhir.");
            return;
        }
        ReportService.cetakPembayaran(awal, akhir);
    }

    // ========================= Util =========================

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanErrorDB(String aksi, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Gagal " + aksi + ": " + ex.getMessage()
                        + "\nPastikan MySQL aktif dan database db_sikursus tersedia.",
                "Error Database", JOptionPane.ERROR_MESSAGE);
    }
}
