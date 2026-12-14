package view;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class KursusFrame extends JFrame {
    private static final Color HIJAU = new Color(22, 101, 52);
    private static final Color HIJAU_MUDA = new Color(238, 248, 242);

    // Pengaturan bawaan XAMPP (user root, tanpa password)
    private static final String URL = "jdbc:mysql://localhost:3306/db_sikursus";
    private static final String USER = "root";
    private static final String PASS = "";

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbLevel = new JComboBox<>(
            new String[]{"BASIC", "INTERMEDIATE", "ADVANCED"});
    private final JTextField txtBiaya = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Kode", "Nama Kursus", "Level", "Biaya"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public KursusFrame() {
        setTitle("Master Kursus - SIKURSUS");
        setSize(760, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(HIJAU_MUDA);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setOpaque(false);
        form.add(new JLabel("Kode Kursus"));
        form.add(txtKode);
        form.add(new JLabel("Nama Kursus"));
        form.add(txtNama);
        form.add(new JLabel("Level"));
        form.add(cmbLevel);
        form.add(new JLabel("Biaya (angka saja)"));
        form.add(txtBiaya);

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
        JLabel judul = new JLabel("Master Kursus");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        judul.setOpaque(true);
        judul.setBackground(HIJAU);
        judul.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel layar = new JPanel(new BorderLayout());
        layar.add(judul, BorderLayout.NORTH);
        layar.add(root, BorderLayout.CENTER);
        setContentPane(layar);

        muatData();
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
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus, level, biaya FROM kursus";
        try (Connection c = koneksi();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2),
                    rs.getString(3), rs.getString(4), rs.getString(5)});
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat data: " + ex.getMessage());
        }
    }

    private void tambah() {
        if (valid()) {
            jalankan("INSERT INTO kursus (kode_kursus, nama_kursus, level, biaya) VALUES (?, ?, ?, ?)",
                    isian());
        }
    }

    private void ubah() {
        Integer id = idTerpilih();
        if (id != null && valid()) {
            Object[] d = isian();
            jalankan("UPDATE kursus SET kode_kursus=?, nama_kursus=?, level=?, biaya=? WHERE id_kursus=?",
                    d[0], d[1], d[2], d[3], id);
        }
    }

    private void hapus() {
        Integer id = idTerpilih();
        if (id != null && JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            jalankan("DELETE FROM kursus WHERE id_kursus=?", id);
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
        return new Object[]{txtKode.getText().trim(), txtNama.getText().trim(),
            cmbLevel.getSelectedItem(), txtBiaya.getText().trim()};
    }

    private boolean valid() {
        for (Object o : isian()) {
            if (o.toString().isEmpty()) {
                pesan("Semua kolom wajib diisi.");
                return false;
            }
        }
        try {
            if (new java.math.BigDecimal(txtBiaya.getText().trim()).signum() < 0) {
                pesan("Biaya tidak boleh negatif.");
                return false;
            }
        } catch (NumberFormatException ex) {
            pesan("Biaya harus angka, contoh: 500000");
            return false;
        }
        return true;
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
            txtKode.setText(String.valueOf(model.getValueAt(baris, 1)));
            txtNama.setText(String.valueOf(model.getValueAt(baris, 2)));
            cmbLevel.setSelectedItem(String.valueOf(model.getValueAt(baris, 3)));
            txtBiaya.setText(String.valueOf(model.getValueAt(baris, 4)));
        }
    }

    private void bersihkan() {
        txtKode.setText("");
        txtNama.setText("");
        cmbLevel.setSelectedIndex(0);
        txtBiaya.setText("");
        tabel.clearSelection();
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}