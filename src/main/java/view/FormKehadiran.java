package view;

import dao.KehadiranDAO;
import dao.PembayaranDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;
import model.PendaftaranItem;

/**
 * UAS III: Modul Kehadiran peserta per pertemuan kelas.
 * Seluruh SQL berada di DAO.
 */
public class FormKehadiran extends JFrame {

    private static final Color BLUE = new Color(13, 94, 255);
    private static final String[] STATUS = {"HADIR", "IZIN", "SAKIT", "ALPA"};

    private final KehadiranDAO dao = new KehadiranDAO();
    // Daftar pendaftar memakai method yang sudah ada pada project
    private final PembayaranDAO pendaftaranDao = new PembayaranDAO();

    private JComboBox<PendaftaranItem> cmbPendaftaran;
    private JSpinner spnPertemuan;
    private JTextField txtTanggal;
    private JComboBox<String> cmbStatus;
    private JTextField txtKeterangan;
    private JTextField txtCari;

    private JTable tabel;
    private DefaultTableModel modelTabel;

    private int idTerpilih = -1;

    public FormKehadiran() {
        initComponents();
        setLocationRelativeTo(null);
        resetForm();
        muatData();
    }

    private void initComponents() {
        setTitle("Kehadiran - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(900, 560));
        setLayout(new BorderLayout());

        JLabel lblJudul = new JLabel("Kehadiran Peserta", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblJudul.setForeground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        header.add(lblJudul, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelTabel(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Form Kehadiran"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;

        cmbPendaftaran = new JComboBox<>();
        spnPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        txtTanggal = new JTextField();
        cmbStatus = new JComboBox<>(STATUS);
        txtKeterangan = new JTextField();

        tambahBaris(panel, c, 0, "Peserta / Pendaftaran", cmbPendaftaran);
        tambahBaris(panel, c, 1, "Pertemuan", spnPertemuan);
        tambahBaris(panel, c, 2, "Tanggal (yyyy-MM-dd)", txtTanggal);
        tambahBaris(panel, c, 3, "Status", cmbStatus);
        tambahBaris(panel, c, 4, "Keterangan", txtKeterangan);

        JButton btnSimpan = tombol("Simpan", new Color(66, 165, 245));
        JButton btnUbah = tombol("Ubah", new Color(13, 110, 253));
        JButton btnHapus = tombol("Hapus", new Color(250, 112, 96));
        JButton btnReset = tombol("Reset", new Color(108, 130, 160));

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            resetForm();
            muatData();
        });

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        tombolPanel.add(btnSimpan);
        tombolPanel.add(btnUbah);
        tombolPanel.add(btnHapus);
        tombolPanel.add(btnReset);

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
        panel.setBorder(BorderFactory.createTitledBorder("Data Kehadiran"));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        txtCari = new JTextField(20);
        JButton btnCari = tombol("Cari", new Color(0, 191, 150));
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
        atas.add(new JLabel("Cari"));
        atas.add(txtCari);
        atas.add(btnCari);
        panel.add(atas, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(new Object[]{
                "ID", "Pendaftaran", "Peserta", "Kelas", "Pertemuan", "Tanggal", "Status", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            // Agar kolom angka diurutkan sebagai angka (2 sebelum 10)
            @Override
            public Class<?> getColumnClass(int column) {
                return (column == 0 || column == 1 || column == 4) ? Integer.class : Object.class;
            }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(22);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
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
            for (PendaftaranItem item : pendaftaranDao.getPendaftaranItems()) {
                cmbPendaftaran.addItem(item);
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("memuat data pendaftaran", ex);
        }
    }

    private void muatData() {
        try {
            java.util.List<Kehadiran> list = dao.search(txtCari.getText().trim());
            idTerpilih = -1;
            // bersihkan penanda baris lama agar sorter tabel tidak memberi WARNING
            tabel.getSelectionModel().setAnchorSelectionIndex(-1);
            ((DefaultListSelectionModel) tabel.getSelectionModel()).moveLeadSelectionIndex(-1);
            modelTabel.setRowCount(0);
            for (Kehadiran k : list) {
                modelTabel.addRow(new Object[]{
                    k.getIdKehadiran(),
                    k.getIdPendaftaran(),
                    k.getNamaPeserta(),
                    k.getNamaKelas(),
                    k.getPertemuan(),
                    k.getTanggal(),
                    k.getStatus(),
                    k.getKeterangan()
                });
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("memuat data kehadiran", ex);
        }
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
        spnPertemuan.setValue(modelTabel.getValueAt(row, 4));
        txtTanggal.setText(String.valueOf(modelTabel.getValueAt(row, 5)));
        cmbStatus.setSelectedItem(modelTabel.getValueAt(row, 6));
        Object ket = modelTabel.getValueAt(row, 7);
        txtKeterangan.setText(ket == null ? "" : ket.toString());
    }

    private void resetForm() {
        idTerpilih = -1;
        tabel.clearSelection();
        muatPendaftaran();
        spnPertemuan.setValue(1);
        txtTanggal.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
    }

    // ===================== Validasi & CRUD =====================

    /** Membaca dan memvalidasi isi form. Mengembalikan null jika ada input yang salah. */
    private Kehadiran bacaForm() {
        PendaftaranItem item = (PendaftaranItem) cmbPendaftaran.getSelectedItem();
        if (item == null) {
            peringatan("Pilih peserta / pendaftaran terlebih dahulu.");
            return null;
        }
        java.sql.Date tanggal;
        try {
            tanggal = java.sql.Date.valueOf(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Tanggal tidak valid. Gunakan format yyyy-MM-dd (contoh: 2026-12-12).");
            txtTanggal.requestFocus();
            return null;
        }
        String keterangan = txtKeterangan.getText().trim();
        if (keterangan.length() > 255) {
            peringatan("Keterangan maksimal 255 karakter.");
            return null;
        }
        return new Kehadiran(
                item.getIdPendaftaran(),
                (Integer) spnPertemuan.getValue(),
                tanggal,
                (String) cmbStatus.getSelectedItem(),
                keterangan);
    }

    private void simpan() {
        Kehadiran k = bacaForm();
        if (k == null) {
            return;
        }
        try {
            if (dao.insert(k)) {
                JOptionPane.showMessageDialog(this, "Kehadiran berhasil disimpan.");
                resetForm();
                muatData();
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("menyimpan kehadiran", ex);
        }
    }

    private void ubah() {
        if (idTerpilih < 0) {
            peringatan("Pilih data kehadiran pada tabel yang akan diubah.");
            return;
        }
        Kehadiran k = bacaForm();
        if (k == null) {
            return;
        }
        k.setIdKehadiran(idTerpilih);
        try {
            if (dao.update(k)) {
                JOptionPane.showMessageDialog(this, "Kehadiran berhasil diubah.");
                resetForm();
                muatData();
            } else {
                peringatan("Data kehadiran tidak ditemukan.");
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("mengubah kehadiran", ex);
        }
    }

    private void hapus() {
        if (idTerpilih < 0) {
            peringatan("Pilih data kehadiran pada tabel yang akan dihapus.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus kehadiran ID " + idTerpilih + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(idTerpilih)) {
                JOptionPane.showMessageDialog(this, "Kehadiran berhasil dihapus.");
                resetForm();
                muatData();
            }
        } catch (SQLException ex) {
            tampilkanErrorDB("menghapus kehadiran", ex);
        }
    }

    // ========================= Util =========================

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanErrorDB(String aksi, SQLException ex) {
        // 1062 = duplikat UNIQUE KEY (peserta + pertemuan)
        String pesan = ex.getErrorCode() == 1062
                ? "Kehadiran peserta ini pada pertemuan tersebut sudah tercatat."
                : "Gagal " + aksi + ": " + ex.getMessage()
                        + "\nPastikan MySQL aktif dan tabel kehadiran sudah dibuat (database/kehadiran.sql).";
        JOptionPane.showMessageDialog(this, pesan, "Error Database", JOptionPane.ERROR_MESSAGE);
    }
}
