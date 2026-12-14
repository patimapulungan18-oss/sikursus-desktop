package dao;

import config.Database;
import model.UserProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfilDAO {

    public UserProfile findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, role, aktif, nama_lengkap, email, no_hp, foto_path "
                   + "FROM users WHERE id_user = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                UserProfile u = new UserProfile();
                u.setIdUser(rs.getInt("id_user"));
                u.setUsername(rs.getString("username"));
                u.setRole(rs.getString("role"));
                u.setAktif(rs.getBoolean("aktif"));
                u.setNamaLengkap(rs.getString("nama_lengkap"));
                u.setEmail(rs.getString("email"));
                u.setNoHp(rs.getString("no_hp"));
                u.setFotoPath(rs.getString("foto_path"));
                return u;
            }
        }
    }

    public boolean updateProfil(UserProfile u) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap = ?, email = ?, no_hp = ?, foto_path = ? "
                   + "WHERE id_user = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNamaLengkap());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getNoHp());
            ps.setString(4, u.getFotoPath());
            ps.setInt(5, u.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public String getPasswordHash(int idUser) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("password_hash") : null;
            }
        }
    }

    public boolean updatePassword(int idUser, String hashBaru) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id_user = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hashBaru);
            ps.setInt(2, idUser);
            return ps.executeUpdate() > 0;
        }
    }
}