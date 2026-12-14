package view;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class KelasFrame extends JFrame {
    private static final Color HIJAU = new Color(22, 101, 52);
    private static final Color HIJAU_MUDA = new Color(238, 248, 242);

    // Pengaturan bawaan XAMPP (user root, tanpa password)
    private static final String URL = "jdbc:mysql://localhost:3306/db_sikursus";
    private static final String USER = "root";
    private static final String PASS = "";

    private final JComboBox<String> cmbKursus = new JComboBox<>();
    private final JComboBox<String> cmbInstruktur = new JComboBox<>();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtKapasitas = new JTextField("20");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Kursus", "Instruktur", "Nama Kelas", "Tanggal Mulai", "Kapasitas"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public KelasFrame() {
        setTitle("Master Kelas - SIKURSUS");
        setSize(860, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(HIJAU_MUDA);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setOpaque(false);
        form.add(new JLabel("Kursus"));
        form.add(cmbKursus);
        form.add(new JLabel("Instruktur"));
        form.add(cmbInstruktur);
        form.add(new JLabel("Nama Kelas"));
        form.add(txtNama);
        form.add(new JLabel("Tanggal Mulai (yyyy-MM-dd)"));
        form.add(txtTanggal);
        form.add(new JLabel("Kapasitas"));
        form.add(txtKapasitas);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tombol.setOpaque(false);
        tombol.add(tombolHijau("Tambah", this::tambah));
        tombol.add(Box.createHorizontalStrut(8));
        tombol.add(tombolHijau("Ubah", this::ubah));
        tombol.add(Box.createHorizontalStrut(8));
        tombol.add(tombolHijau("Hapus", this::hapus));
        tombol.add(Box.createHorizontalStrut(8));
        tombol.add(tombolHijau("Bersihkan", this::bersihkan));

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        tabel.setRowHeight(26);
        tabel.setGridColor(new Color(167, 214, 184));
        tabel.setSelectionBackground(new Color(192, 226, 204));
        tabel.setSelectionForeground(Color.BLACK);
        javax.swing.table.DefaultTableCellRenderer kepala = new javax.swing.table.DefaultTableCellRenderer();
        kepala.setBackground(HIJAU);
        kepala.setForeground(Color.WHITE);
        kepala.setHorizontalAlignment(SwingConstants.CENTER);
        tabel.getTableHeader().setDefaultRenderer(kepala);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> isiForm());

        root.add(atas, BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.getViewport().setBackground(Color.WHITE);
        gulir.setBorder(BorderFactory.createLineBorder(new Color(167, 214, 184)));
        root.add(gulir, BorderLayout.CENTER);
        JLabel judul = new JLabel("Master Kelas");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        judul.setOpaque(true);
        judul.setBackground(HIJAU);
        judul.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel layar = new JPanel(new BorderLayout());
        layar.add(judul, BorderLayout.NORTH);
        layar.add(root, BorderLayout.CENTER);
        setContentPane(layar);

        isiPilihan(cmbKursus, "SELECT CONCAT(id_kursus, ' - ', nama_kursus) FROM kursus");
        isiPilihan(cmbInstruktur, "SELECT CONCAT(id_instruktur, ' - ', nama) FROM instruktur");
        muatData();
    }

    private void isiPilihan(JComboBox<String> combo, String sql) {
        try (Connection c = koneksi();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                combo.addItem(rs.getString(1));
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat pilihan: " + ex.getMessage());
        }
    }

    private int idDari(JComboBox<String> combo) {
        return Integer.parseInt(String.valueOf(combo.getSelectedItem()).split(" - ")[0]);
    }

    private JButton tombolHijau(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setBackground(HIJAU);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private Connection koneksi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void muatData() {
        model.setRowCount(0);
        String sql = "SELECT k.id_kelas, CONCAT(s.id_kursus, ' - ', s.nama_kursus), "
                + "CONCAT(i.id_instruktur, ' - ', i.nama), k.nama_kelas, k.tanggal_mulai, k.kapasitas "
                + "FROM kelas k JOIN kursus s ON s.id_kursus = k.id_kursus "
                + "JOIN instruktur i ON i.id_instruktur = k.id_instruktur";
        try (Connection c = koneksi();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getInt(6)});
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat data: " + ex.getMessage());
        }
    }

    private void tambah() {
        if (valid()) {
            jalankan("INSERT INTO kelas (id_kursus, id_instruktur, nama_kelas, tanggal_mulai, kapasitas) VALUES (?, ?, ?, ?, ?)",
                    isian());
        }
    }

    private void ubah() {
        Integer id = idTerpilih();
        if (id != null && valid()) {
            Object[] d = isian();
            jalankan("UPDATE kelas SET id_kursus=?, id_instruktur=?, nama_kelas=?, tanggal_mulai=?, kapasitas=? WHERE id_kelas=?",
                    d[0], d[1], d[2], d[3], d[4], id);
        }
    }

    private void hapus() {
        Integer id = idTerpilih();
        if (id != null && JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            jalankan("DELETE FROM kelas WHERE id_kelas=?", id);
        }
    }

    private void jalankan(String sql, Object... nilai) {
        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < nilai.length; i++) {
                ps.setObject(i + 1, nilai[i]);
            }
            ps.executeUpdate();
            bersihkan();
            muatData();
            pesan("Berhasil.");
        } catch (SQLException ex) {
            pesan("Gagal: " + ex.getMessage());
        }
    }

    private Object[] isian() {
        return new Object[]{idDari(cmbKursus), idDari(cmbInstruktur), txtNama.getText().trim(),
            txtTanggal.getText().trim(), Integer.parseInt(txtKapasitas.getText().trim())};
    }

    private boolean valid() {
        if (cmbKursus.getSelectedItem() == null || cmbInstruktur.getSelectedItem() == null) {
            pesan("Isi dulu data Kursus dan Instruktur.");
            return false;
        }
        if (txtNama.getText().trim().isEmpty()) {
            pesan("Nama kelas wajib diisi.");
            return false;
        }
        try {
            java.time.LocalDate.parse(txtTanggal.getText().trim());
            if (Integer.parseInt(txtKapasitas.getText().trim()) > 0) {
                return true;
            }
            pesan("Kapasitas harus lebih dari 0.");
        } catch (java.time.format.DateTimeParseException ex) {
            pesan("Tanggal harus yyyy-MM-dd, contoh: 2026-12-20");
        } catch (NumberFormatException ex) {
            pesan("Kapasitas harus angka.");
        }
        return false;
    }

    private Integer idTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih dulu data di tabel.");
            return null;
        }
        return (Integer) model.getValueAt(baris, 0);
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        if (baris >= 0) {
            cmbKursus.setSelectedItem(model.getValueAt(baris, 1));
            cmbInstruktur.setSelectedItem(model.getValueAt(baris, 2));
            txtNama.setText(String.valueOf(model.getValueAt(baris, 3)));
            txtTanggal.setText(String.valueOf(model.getValueAt(baris, 4)));
            txtKapasitas.setText(String.valueOf(model.getValueAt(baris, 5)));
        }
    }

    private void bersihkan() {
        txtNama.setText("");
        txtTanggal.setText("");
        txtKapasitas.setText("20");
        tabel.clearSelection();
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}