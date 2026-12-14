package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import javax.swing.*;
import javax.swing.border.*;
import report.ReportService;
import util.UserSession;
import util.WindowManager;

public class DashboardBaru extends JFrame {
    static final Color HIJAU = new Color(22, 101, 52);
    static final Color HIJAU_DARK = new Color(16, 76, 39);
    static final Color HIJAU_LIGHT = new Color(34, 139, 78);
    static final Color BG = new Color(238, 248, 242);
    static final Color HIJAU_PUCAT = new Color(243, 250, 245);
    static final Color GRAY = new Color(68, 107, 84);
    static final Color LINE = new Color(167, 214, 184);

    private final String username;
    private final String role;
    private final boolean admin;

    public DashboardBaru(String username, String role) {
        this.username = username;
        this.role = role.toUpperCase();
        this.admin = this.role.equals("ADMIN");

        setTitle("Dashboard - SIKURSUS Desktop");
        setSize(1366, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(header(), BorderLayout.NORTH);
        root.add(content(), BorderLayout.CENTER);
        setContentPane(root);
    }

    /* ---------- HEADER ---------- */
    private JPanel header() {
        JPanel h = new JPanel(new GridBagLayout());
        h.setBackground(HIJAU);
        h.setBorder(new EmptyBorder(8, 18, 8, 18));
        h.setPreferredSize(new Dimension(0, 62));

        JPanel brand = column();
        brand.add(label("SIKURSUS", Font.BOLD, 16, Color.WHITE));
        brand.add(label("Desktop Edition", Font.PLAIN, 10, Color.WHITE));

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        menu.setOpaque(false);
        menu.add(menuButton("Master",
                item("Peserta", true), item("Instruktur", admin),
                item("Kursus", admin), item("Kelas", admin)));
        menu.add(menuButton("Transaksi",
                item("Pendaftaran", true), item("Pembayaran", true), item("Kehadiran", true)));
        menu.add(menuButton("Laporan",
                item("Laporan Peserta", true), item("Laporan Pendaftaran", true),
                item("Laporan Pembayaran", true)));
        menu.add(menuButton("Keluar",
                item("Logout", true), item("Tutup Aplikasi", true)));

        // lebar kiri dan kanan disamakan supaya menu pas di tengah
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        left.setOpaque(false);
        left.add(brand);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(profileBox());
        left.setPreferredSize(new Dimension(230, 46));
        right.setPreferredSize(new Dimension(230, 46));

        GridBagConstraints c = new GridBagConstraints();
        h.add(left, c);
        c.weightx = 1;
        h.add(menu, c);
        c.weightx = 0;
        h.add(right, c);
        return h;
    }

    private JButton flatButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(HIJAU);
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(HIJAU_LIGHT); }
            public void mouseExited(MouseEvent e) { b.setBackground(HIJAU); }
        });
        return b;
    }

    private JButton menuButton(String text, JMenuItem... items) {
        JButton b = flatButton(text);
        JPopupMenu popup = new JPopupMenu();
        for (JMenuItem i : items) popup.add(i);
        b.addActionListener(e -> popup.show(b, 0, b.getHeight()));
        return b;
    }

    private JMenuItem item(String name, boolean enabled) {
        JMenuItem m = new JMenuItem(name, dot(enabled ? HIJAU_DARK : new Color(205, 205, 205)));
        m.setDisabledIcon(dot(new Color(205, 205, 205)));
        java.net.URL ikon = getClass().getResource("/icons/" + name.toLowerCase() + ".png");
        if (ikon != null) {
            m.setIcon(new ImageIcon(new ImageIcon(ikon).getImage()
                    .getScaledInstance(40, 20, Image.SCALE_SMOOTH)));
            m.setDisabledIcon(null); // Swing membuat versi abu-abu sendiri
        }
        m.setFont(font(Font.BOLD, 12));
        m.setIconTextGap(16);
        m.setEnabled(enabled);
        m.addActionListener(e -> bukaMenu(name));
        return m;
    }

    private JPanel profileBox() {
        JPanel box = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        box.setBackground(HIJAU_DARK);
        box.setBorder(new LineBorder(HIJAU_LIGHT));

        JPanel text = column();
        JLabel nama = label(username, Font.BOLD, 12, Color.WHITE);
        JLabel peran = label("Role: " + role, Font.PLAIN, 10, Color.WHITE);
        nama.setAlignmentX(RIGHT_ALIGNMENT);
        peran.setAlignmentX(RIGHT_ALIGNMENT);
        text.add(nama);
        text.add(peran);
        box.add(text);
        box.add(new Avatar());

        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter klik = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { bukaMenu("Profil Saya"); }
        };
        box.addMouseListener(klik);
        for (Component comp : box.getComponents()) comp.addMouseListener(klik);
        return box;
    }

    /* ---------- ISI ---------- */
    private JPanel content() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(banner(), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.add(card("HAK AKSES MENU", admin ? "Penuh (Admin)" : "Terbatas",
                "Master, Transaksi, Laporan & Profil"));
        cards.add(card("STATUS PENGGUNA", "Online (" + username + ")", "Terhubung lewat UserSession"));
        cards.add(card("PUSAT LAPORAN", "3 Jenis Laporan", "Peserta, Pendaftaran & Pembayaran"));
        top.add(cards, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 14, 0));
        bottom.setOpaque(false);
        bottom.add(infoPanel(Color.WHITE, "Struktur Menu Utama",
                "Master: Peserta, Instruktur, Kursus, dan Kelas.",
                "Transaksi: Pendaftaran, Pembayaran, dan Kehadiran.",
                "Laporan & Profil: Cetak laporan dan pengaturan akun aktif."));
        bottom.add(infoPanel(HIJAU_PUCAT, "Panduan Singkat Penggunaan",
                "Langkah 1: Lengkapi data Instruktur, Kursus, dan Kelas di menu Master.",
                "Langkah 2: Daftarkan Peserta lalu catat Pembayaran serta Kehadiran.",
                "Langkah 3: Klik foto profil di pojok kanan atas untuk melihat Profil Saya."));
        p.add(bottom, BorderLayout.CENTER);
        return p;
    }

    private JPanel banner() {
        JPanel b = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setPaint(new GradientPaint(0, 0, HIJAU, getWidth(), 0, HIJAU_LIGHT));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(20, 24, 18, 24));

        JPanel text = column();
        text.add(label("Selamat datang kembali, " + username, Font.BOLD, 19, Color.WHITE));
        text.add(Box.createVerticalStrut(4));
        text.add(label("Kelola data master, transaksi kursus, dan laporan SIKURSUS Desktop dari satu layar.",
                Font.PLAIN, 11, Color.WHITE));
        b.add(text, BorderLayout.WEST);

        JLabel mode = label("MODE " + role, Font.BOLD, 11, HIJAU);
        mode.setOpaque(true);
        mode.setBackground(Color.WHITE);
        mode.setBorder(new EmptyBorder(6, 14, 6, 14));
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(mode);
        b.add(wrap, BorderLayout.EAST);
        return b;
    }

    private JPanel card(String title, String value, String note) {
        JPanel c = column();
        c.setOpaque(true);
        c.setBackground(Color.WHITE);
        c.setBorder(new CompoundBorder(new MatteBorder(3, 1, 1, 1, HIJAU),
                new EmptyBorder(14, 16, 14, 16)));
        c.add(label(title, Font.BOLD, 10, GRAY));
        c.add(Box.createVerticalStrut(8));
        c.add(label(value, Font.BOLD, 18, HIJAU));
        c.add(Box.createVerticalStrut(4));
        c.add(label(note, Font.PLAIN, 11, GRAY));
        return c;
    }

    private JPanel infoPanel(Color bg, String title, String... lines) {
        JPanel p = column();
        p.setOpaque(true);
        p.setBackground(bg);
        p.setBorder(new CompoundBorder(new LineBorder(LINE), new EmptyBorder(18, 18, 18, 18)));
        p.add(label(title, Font.BOLD, 13, HIJAU));
        p.add(Box.createVerticalStrut(6));
        for (String line : lines) {
            p.add(Box.createVerticalStrut(8));
            p.add(label(line, Font.PLAIN, 11, Color.DARK_GRAY));
        }
        return p;
    }

    /* ---------- AKSI ---------- */
    private void bukaMenu(String nama) {
        switch (nama) {
            case "Peserta": WindowManager.open(PesertaFrame.class, PesertaFrame::new); break;
            case "Instruktur": WindowManager.open(InstrukturFrame.class, InstrukturFrame::new); break;
            case "Kursus": WindowManager.open(KursusFrame.class, KursusFrame::new); break;
            case "Kelas": WindowManager.open(KelasFrame.class, KelasFrame::new); break;
            case "Pendaftaran": WindowManager.open(FormPendaftaranKursus.class, FormPendaftaranKursus::new); break;
            case "Pembayaran": WindowManager.open(FormPembayaran.class, FormPembayaran::new); break;
            case "Kehadiran": WindowManager.open(FormKehadiran.class, FormKehadiran::new); break;
            case "Laporan Peserta": ReportService.tampilkanLaporanPeserta(); break;
            case "Laporan Pendaftaran": bukaLaporanPendaftaran(); break;
            case "Laporan Pembayaran": bukaLaporanPembayaran(); break;
            case "Profil Saya": WindowManager.open(ProfilSayaFrame.class, ProfilSayaFrame::new); break;
            case "Logout": logout(); break;
            case "Tutup Aplikasi": tutup(); break;
        }
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    private boolean yakin(String teks) {
        return JOptionPane.showConfirmDialog(this, teks, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void logout() {
        if (yakin("Logout dari aplikasi?")) {
            WindowManager.closeAll();
            UserSession.clear();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    private void tutup() {
        if (yakin("Tutup aplikasi SIKURSUS?")) {
            System.exit(0);
        }
    }

    private void bukaLaporanPendaftaran() {
        String id = JOptionPane.showInputDialog(this, "Masukkan ID Pendaftaran (angka):", "1");
        if (id == null) return;
        try {
            ReportService.cetakPendaftaran(Integer.valueOf(id.trim()));
        } catch (NumberFormatException ex) {
            pesan("ID Pendaftaran harus berupa angka bulat.");
        }
    }

    private void bukaLaporanPembayaran() {
        String awal = JOptionPane.showInputDialog(this, "Masukkan Tanggal Awal (yyyy-MM-dd):", "2026-11-01");
        if (awal == null) return;
        String akhir = JOptionPane.showInputDialog(this, "Masukkan Tanggal Akhir (yyyy-MM-dd):", "2026-11-30");
        if (akhir == null) return;

        java.sql.Date tanggalAwal;
        java.sql.Date tanggalAkhir;
        try {
            tanggalAwal = java.sql.Date.valueOf(awal.trim());
            tanggalAkhir = java.sql.Date.valueOf(akhir.trim());
        } catch (IllegalArgumentException ex) {
            pesan("Format tanggal harus yyyy-MM-dd (contoh: 2026-11-01).");
            return;
        }
        if (tanggalAwal.after(tanggalAkhir)) {
            pesan("Tanggal awal tidak boleh setelah tanggal akhir.");
            return;
        }
        ReportService.cetakPembayaran(tanggalAwal, tanggalAkhir);
    }

    /* ---------- BANTUAN ---------- */
    private static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    private static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    private static Icon dot(Color color) {
        return new Icon() {
            public int getIconWidth() { return 14; }
            public int getIconHeight() { return 14; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = smooth(g);
                g2.setColor(color);
                g2.fillOval(x, y, 14, 14);
                g2.dispose();
            }
        };
    }

    /** Foto bulat. Taruh file profil.png di src/images; kalau tidak ada, tampil huruf awal. */
    private class Avatar extends JComponent {
        private final java.net.URL url = DashboardBaru.class.getResource("/images/profil.png");
        private final Image foto = url == null ? null : new ImageIcon(url).getImage();

        public Dimension getPreferredSize() { return new Dimension(34, 34); }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fillOval(0, 0, 34, 34);
            if (foto != null) {
                g2.clip(new Ellipse2D.Float(2, 2, 30, 30));
                g2.drawImage(foto, 2, 2, 30, 30, this);
            } else {
                g2.setColor(HIJAU);
                g2.setFont(font(Font.BOLD, 16));
                String s = username.substring(0, 1).toUpperCase();
                g2.drawString(s, 17 - g2.getFontMetrics().stringWidth(s) / 2, 23);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}