package view;

import dao.ProfilDAO;
import model.User;
import model.UserProfile;
import util.PasswordUtil;
import util.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

public class ProfilSayaFrame extends JFrame {

    private static final Color HIJAU = new Color(14, 107, 58);

    private final ProfilDAO dao = new ProfilDAO();
    private UserProfile profil;
    private String fotoPath;

    private final JTextField txtUsername = new JTextField();
    private final JTextField txtRole = new JTextField();
    private final JTextField txtStatus = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JLabel lblFoto = new JLabel("Tidak ada foto", SwingConstants.CENTER);

    private final JPasswordField txtLama = new JPasswordField();
    private final JPasswordField txtBaru = new JPasswordField();
    private final JPasswordField txtKonfirmasi = new JPasswordField();

    public ProfilSayaFrame() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setSize(900, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new GridLayout(1, 2, 20, 0));
        isi.setBackground(Color.WHITE);
        isi.setBorder(new EmptyBorder(10, 20, 20, 20));
        isi.add(buatPanelProfil());
        isi.add(buatPanelPassword());
        add(isi, BorderLayout.CENTER);

        muatData();
    }

    // ---------- TAMPILAN ----------

    private JPanel buatHeader() {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(15, 20, 5, 20));
        JLabel judul = new JLabel("Profil Saya");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        judul.setForeground(HIJAU);
        JLabel sub = new JLabel("Kelola data akun dan keamanan Anda");
        sub.setForeground(Color.GRAY);
        p.add(judul);
        p.add(sub);
        return p;
    }

    private JPanel buatPanelProfil() {
        JPanel p = panelBerjudul("Edit Profil");
        GridBagConstraints g = konstrain();

        for (JTextField f : new JTextField[]{txtUsername, txtRole, txtStatus}) {
            f.setEditable(false);
            f.setBackground(new Color(238, 238, 238));
        }
        lblFoto.setPreferredSize(new Dimension(110, 110));
        lblFoto.setBorder(BorderFactory.createLineBorder(HIJAU));

        JButton btnFoto = tombolHijau("Pilih Foto");
        btnFoto.addActionListener(e -> pilihFoto());
        JButton btnSimpan = tombolHijau("Simpan Perubahan");
        btnSimpan.addActionListener(e -> simpanProfil());

        int r = 0;
        r = baris(p, g, r, "Username", txtUsername);
        r = baris(p, g, r, "Role", txtRole);
        r = baris(p, g, r, "Status Akun", txtStatus);
        r = baris(p, g, r, "Nama Lengkap", txtNama);
        r = baris(p, g, r, "Email", txtEmail);
        r = baris(p, g, r, "No. HP", txtHp);
        r = baris(p, g, r, "Foto Profil", lblFoto);
        r = baris(p, g, r, "", btnFoto);
        baris(p, g, r, "", btnSimpan);
        return p;
    }

    private JPanel buatPanelPassword() {
        JPanel p = panelBerjudul("Ganti Password");
        GridBagConstraints g = konstrain();

        JButton btnGanti = tombolHijau("Ganti Password");
        btnGanti.addActionListener(e -> gantiPassword());

        int r = 0;
        r = baris(p, g, r, "Password Lama", bungkusDenganMata(txtLama));
        r = baris(p, g, r, "Password Baru", bungkusDenganMata(txtBaru));
        r = baris(p, g, r, "Konfirmasi Password Baru", bungkusDenganMata(txtKonfirmasi));
        r = baris(p, g, r, "", btnGanti);

        g.gridy = r; g.weighty = 1;
        p.add(new JLabel(), g);
        return p;
    }

    /** Membungkus kolom password dengan tombol ikon mata (tampil/sembunyikan). */
    private JPanel bungkusDenganMata(JPasswordField field) {
        final char echoAsli = field.getEchoChar();

        JToggleButton mata = new JToggleButton(new EyeIcon(false, HIJAU));
        mata.setPreferredSize(new Dimension(36, 28));
        mata.setBackground(Color.WHITE);
        mata.setFocusPainted(false);
        mata.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150)));
        mata.setToolTipText("Tampilkan / sembunyikan password");
        mata.addActionListener(e -> {
            boolean tampil = mata.isSelected();
            field.setEchoChar(tampil ? (char) 0 : echoAsli);
            mata.setIcon(new EyeIcon(tampil, HIJAU));
        });

        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.setBackground(Color.WHITE);
        p.add(field, BorderLayout.CENTER);
        p.add(mata, BorderLayout.EAST);
        return p;
    }

    /** Ikon mata digambar lewat kode. Bila 'tampil' true, mata dicoret. */
    private static class EyeIcon implements Icon {
        private final boolean tampil;
        private final Color warna;

        EyeIcon(boolean tampil, Color warna) {
            this.tampil = tampil;
            this.warna = warna;
        }

        @Override public int getIconWidth() { return 22; }
        @Override public int getIconHeight() { return 16; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(1.6f));

            int w = getIconWidth();
            int h = getIconHeight();

            Path2D mata = new Path2D.Double();
            mata.moveTo(x + 1, y + h / 2.0);
            mata.quadTo(x + w / 2.0, y - 4, x + w - 1, y + h / 2.0);
            mata.quadTo(x + w / 2.0, y + h + 4, x + 1, y + h / 2.0);
            g2.draw(mata);

            g2.fillOval(x + w / 2 - 3, y + h / 2 - 3, 6, 6);

            if (tampil) {
                g2.drawLine(x + 3, y + h, x + w - 3, y);
            }
            g2.dispose();
        }
    }

    // ---------- LOGIKA ----------

    private void muatData() {
        try {
            // Data diambil dari SESSION, bukan dipilih dari tabel
            User login = UserSession.getCurrentUser();
            if (login == null) {
                info("Sesi login tidak ditemukan. Silakan login ulang.");
                dispose();
                return;
            }
            profil = dao.findById(login.getIdUser());
            if (profil == null) {
                info("Data user tidak ditemukan.");
                dispose();
                return;
            }
            txtUsername.setText(profil.getUsername());
            txtRole.setText(profil.getRole());
            txtStatus.setText(profil.isAktif() ? "Aktif" : "Nonaktif");
            txtNama.setText(kosongKeBlank(profil.getNamaLengkap()));
            txtEmail.setText(kosongKeBlank(profil.getEmail()));
            txtHp.setText(kosongKeBlank(profil.getNoHp()));
            fotoPath = profil.getFotoPath();
            tampilkanFoto(fotoPath);
        } catch (Exception ex) {
            info("Gagal memuat profil: " + ex.getMessage());
        }
    }

    private void simpanProfil() {
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String hp = txtHp.getText().trim();

        if (nama.isEmpty()) { info("Nama lengkap wajib diisi."); return; }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            info("Format email tidak valid."); return;
        }
        if (!hp.isEmpty() && !hp.matches("^[0-9]{8,15}$")) {
            info("No. HP harus berupa angka 8 sampai 15 digit."); return;
        }
        try {
            profil.setNamaLengkap(nama);
            profil.setEmail(email);
            profil.setNoHp(hp);
            profil.setFotoPath(fotoPath);
            if (dao.updateProfil(profil)) info("Profil berhasil disimpan.");
            else info("Profil gagal disimpan.");
        } catch (Exception ex) {
            info("Error: " + ex.getMessage());
        }
    }

    private void gantiPassword() {
        char[] lama = txtLama.getPassword();
        char[] baru = txtBaru.getPassword();
        char[] konfirmasi = txtKonfirmasi.getPassword();
        try {
            String hashDb = dao.getPasswordHash(profil.getIdUser());

            // 1. Password lama salah
            if (!PasswordUtil.verify(lama, hashDb)) {
                info("Password lama salah."); return;
            }
            // 2. Password baru kosong
            if (baru.length == 0) {
                info("Password baru tidak boleh kosong."); return;
            }
            // 3. Konfirmasi tidak sama
            if (!Arrays.equals(baru, konfirmasi)) {
                info("Konfirmasi password tidak sama."); return;
            }
            // 4. Password baru sama dengan password lama
            if (PasswordUtil.verify(baru, hashDb)) {
                info("Password baru tidak boleh sama dengan password lama."); return;
            }
            // 5. Hash, lalu simpan ke database
            String hashBaru = PasswordUtil.hash(baru);
            if (dao.updatePassword(profil.getIdUser(), hashBaru)) {
                info("Password berhasil diganti. Gunakan password baru saat login berikutnya.");
                txtLama.setText("");
                txtBaru.setText("");
                txtKonfirmasi.setText("");
            } else {
                info("Password gagal diganti.");
            }
        } catch (Exception ex) {
            info("Error: " + ex.getMessage());
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (jpg, jpeg, png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            File sumber = fc.getSelectedFile();
            String nama = sumber.getName();
            String ext = nama.substring(nama.lastIndexOf('.'));
            Path folder = Paths.get("profile_photos");
            Files.createDirectories(folder);
            Path tujuan = folder.resolve("user_" + profil.getIdUser() + ext);
            Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
            fotoPath = tujuan.toString();
            tampilkanFoto(fotoPath);
        } catch (Exception ex) {
            info("Gagal memilih foto: " + ex.getMessage());
        }
    }

    private void tampilkanFoto(String path) {
        if (path == null || path.isEmpty() || !new File(path).exists()) {
            lblFoto.setIcon(null);
            lblFoto.setText("Tidak ada foto");
            return;
        }
        Image img = new ImageIcon(path).getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(img));
    }

    // ---------- BANTUAN ----------

    private JPanel panelBerjudul(String judul) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(HIJAU), judul,
                0, 0, new Font("SansSerif", Font.BOLD, 13), HIJAU));
        return p;
    }

    private GridBagConstraints konstrain() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        return g;
    }

    private JButton tombolHijau(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(HIJAU);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private int baris(JPanel p, GridBagConstraints g, int r, String label, JComponent isi) {
        g.gridx = 0; g.gridy = r; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(isi, g);
        return r + 1;
    }

    private String kosongKeBlank(String s) { return s == null ? "" : s; }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Profil Saya", JOptionPane.INFORMATION_MESSAGE);
    }
}