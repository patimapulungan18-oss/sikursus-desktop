package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

public class KehadiranDAO {

    private static final String SELECT_DASAR =
            "SELECT k.id_kehadiran, k.id_pendaftaran, k.pertemuan, k.tanggal, k.status, "
            + "k.keterangan, ps.nama AS nama_peserta, kls.nama_kelas "
            + "FROM kehadiran k "
            + "INNER JOIN pendaftaran p ON k.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

    /** Keyword kosong berarti menampilkan semua data. */
    public List<Kehadiran> search(String keyword) throws SQLException {
        String sql = SELECT_DASAR
                + "WHERE ps.nama LIKE ? OR kls.nama_kelas LIKE ? OR k.status LIKE ? "
                + "ORDER BY k.id_kehadiran DESC";
        List<Kehadiran> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            for (int i = 1; i <= 3; i++) {
                ps.setString(i, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Kehadiran k = new Kehadiran(
                            rs.getInt("id_pendaftaran"),
                            rs.getInt("pertemuan"),
                            rs.getDate("tanggal"),
                            rs.getString("status"),
                            rs.getString("keterangan"));
                    k.setIdKehadiran(rs.getInt("id_kehadiran"));
                    k.setNamaPeserta(rs.getString("nama_peserta"));
                    k.setNamaKelas(rs.getString("nama_kelas"));
                    list.add(k);
                }
            }
        }
        return list;
    }

    public boolean insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, k);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran = ?, pertemuan = ?, tanggal = ?, "
                + "status = ?, keterangan = ? WHERE id_kehadiran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, k);
            ps.setInt(6, k.getIdKehadiran());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() > 0;
        }
    }

    private void isiParameter(PreparedStatement ps, Kehadiran k) throws SQLException {
        ps.setInt(1, k.getIdPendaftaran());
        ps.setInt(2, k.getPertemuan());
        ps.setDate(3, k.getTanggal());
        ps.setString(4, k.getStatus());
        ps.setString(5, k.getKeterangan());
    }
}
