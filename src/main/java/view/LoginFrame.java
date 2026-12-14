package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.Path2D;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import model.User;
import util.UserSession;

public class LoginFrame extends JFrame {
    // Palet warna: Tema Hijau
    private static final Color COLOR_GREEN_DARK = new Color(22, 101, 52);
    private static final Color COLOR_GREEN_ACCENT = new Color(34, 139, 78);
    private static final Color COLOR_BG_SOFT_GREEN = new Color(238, 248, 242);
    private static final Color COLOR_BORDER_GREEN = new Color(167, 214, 184);
    private static final Color COLOR_TEXT_MUTED = new Color(68, 107, 84);

    private final UserDAO userDAO = new UserDAO();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private JTextField txtUsername;
    private JPasswordField pwdPassword;
    private JButton btnLogin;
    private JButton btnKeluar;
    private JLabel lblInfo;

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void initComponents() {
        setTitle("Login - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 340);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG_SOFT_GREEN);

        // Panel Utama dengan Padding
        JPanel panelMain = new JPanel();
        panelMain.setLayout(new BoxLayout(panelMain, BoxLayout.Y_AXIS));
        panelMain.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panelMain.setBackground(COLOR_BG_SOFT_GREEN);

        // 1. Judul Aplikasi
        JLabel lblTitle = new JLabel("SIKURSUS Desktop");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(COLOR_GREEN_DARK);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblTitle);
        panelMain.add(Box.createVerticalStrut(5));

        // Sub-judul
        JLabel lblSubTitle = new JLabel("Sistem Informasi Manajemen Kursus & Pelatihan");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubTitle.setForeground(COLOR_TEXT_MUTED);
        lblSubTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblSubTitle);
        panelMain.add(Box.createVerticalStrut(15));

        // Info Text ("Masukkan akun SIKURSUS")
        lblInfo = new JLabel("Masukkan akun SIKURSUS");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblInfo.setForeground(COLOR_GREEN_ACCENT);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(lblInfo);
        panelMain.add(Box.createVerticalStrut(20));

        // Panel Form Input (Username & Password)
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(COLOR_BG_SOFT_GREEN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username Label & Textfield
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(COLOR_GREEN_DARK);
        panelForm.add(lblUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsername.setBackground(Color.WHITE);
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_GREEN),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        panelForm.add(txtUsername, gbc);

        // Password Label & PasswordField
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPass.setForeground(COLOR_GREEN_DARK);
        panelForm.add(lblPass, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        pwdPassword = new JPasswordField(20);
        pwdPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pwdPassword.setBackground(Color.WHITE);
        pwdPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER_GREEN),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        panelForm.add(buatPasswordDenganMata(pwdPassword), gbc);

        panelForm.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(panelForm);
        panelMain.add(Box.createVerticalStrut(20));

        // Panel Tombol (Login Hijau Tua, Keluar Hijau Daun/Aksen)
        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panelButton.setBackground(COLOR_BG_SOFT_GREEN);

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(COLOR_GREEN_DARK);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(90, 30));

        btnKeluar = new JButton("Keluar");
        btnKeluar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnKeluar.setBackground(COLOR_GREEN_ACCENT);
        btnKeluar.setForeground(Color.WHITE);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setPreferredSize(new Dimension(90, 30));

        panelButton.add(btnLogin);
        panelButton.add(btnKeluar);
        panelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelMain.add(panelButton);

        add(panelMain, BorderLayout.CENTER);

        // Event Listener Tombol
        btnLogin.addActionListener(this::btnLoginActionPerformed);
        btnKeluar.addActionListener(this::btnKeluarActionPerformed);
    }

    /** Membungkus kolom password dengan tombol ikon mata (tampil/sembunyikan). */
    private JPanel buatPasswordDenganMata(JPasswordField field) {
        final char echoAsli = field.getEchoChar();

        JToggleButton mata = new JToggleButton(new EyeIcon(false, COLOR_GREEN_DARK));
        mata.setPreferredSize(new Dimension(38, 28));
        mata.setBackground(Color.WHITE);
        mata.setFocusPainted(false);
        mata.setFocusable(false); // supaya tombol Enter tetap memicu tombol Login
        mata.setBorder(BorderFactory.createLineBorder(COLOR_BORDER_GREEN));
        mata.setToolTipText("Tampilkan / sembunyikan password");
        mata.addActionListener(e -> {
            boolean tampil = mata.isSelected();
            field.setEchoChar(tampil ? (char) 0 : echoAsli);
            mata.setIcon(new EyeIcon(tampil, COLOR_GREEN_DARK));
            field.requestFocusInWindow();
        });

        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.setBackground(COLOR_BG_SOFT_GREEN);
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

    private void btnLoginActionPerformed(ActionEvent evt) {
        String username = txtUsername.getText().trim();
        char[] password = pwdPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnLogin.setEnabled(false);

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal. Periksa username, password, atau status user.",
                        "Login Gagal",
                        JOptionPane.WARNING_MESSAGE);
                pwdPassword.setText("");
                pwdPassword.requestFocus();
                return;
            }

            UserSession.setCurrentUser(user);
            dispose();
            SwingUtilities.invokeLater(() -> new DashboardBaru(username, String.valueOf(user.getRole())).setVisible(true));

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengakses database: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            btnLogin.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void btnKeluarActionPerformed(ActionEvent evt) {
        int pilihan = JOptionPane.showConfirmDialog(this, "Tutup aplikasi SIKURSUS?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}