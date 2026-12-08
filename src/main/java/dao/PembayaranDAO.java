package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;
import model.PendaftaranItem;

public class PembayaranDAO {

    private static final String SELECT_DASAR =
            "SELECT pb.id_pembayaran, pb.id_pendaftaran, pb.tanggal_bayar, pb.nominal, "
            + "pb.metode, pb.status, ps.nama AS nama_peserta, kls.nama_kelas "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

    public List<PendaftaranItem> getPendaftaranItems() throws SQLException {
        List<PendaftaranItem> list = new ArrayList<>();
        String sql = "SELECT p.id_pendaftaran, ps.nama AS nama_peserta, kls.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "ORDER BY p.id_pendaftaran DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new PendaftaranItem(
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nama_peserta"),
                        rs.getString("nama_kelas")));
            }
        }
        return list;
    }

    public List<Pembayaran> getAll() throws SQLException {
        return query(SELECT_DASAR + "ORDER BY pb.id_pembayaran DESC", null);
    }

    public List<Pembayaran> search(String keyword) throws SQLException {
        String sql = SELECT_DASAR
                + "WHERE ps.nama LIKE ? OR kls.nama_kelas LIKE ? OR pb.metode LIKE ? "
                + "OR pb.status LIKE ? OR CAST(pb.id_pembayaran AS CHAR) LIKE ? "
                + "ORDER BY pb.id_pembayaran DESC";
        return query(sql, keyword);
    }

    private List<Pembayaran> query(String sql, String keyword) throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (keyword != null) {
                String like = "%" + keyword + "%";
                for (int i = 1; i <= 5; i++) {
                    ps.setString(i, like);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pembayaran pb = new Pembayaran();
                    pb.setIdPembayaran(rs.getInt("id_pembayaran"));
                    pb.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                    pb.setTanggalBayar(rs.getDate("tanggal_bayar"));
                    pb.setNominal(rs.getBigDecimal("nominal"));
                    pb.setMetode(rs.getString("metode"));
                    pb.setStatus(rs.getString("status"));
                    pb.setNamaPeserta(rs.getString("nama_peserta"));
                    pb.setNamaKelas(rs.getString("nama_kelas"));
                    list.add(pb);
                }
            }
        }
        return list;
    }

    /** Mengembalikan id_pembayaran baru, atau -1 jika gagal. */
    public int insert(Pembayaran pb) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pb.getIdPendaftaran());
            ps.setDate(2, pb.getTanggalBayar());
            ps.setBigDecimal(3, pb.getNominal());
            ps.setString(4, pb.getMetode());
            ps.setString(5, pb.getStatus());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
                return 0;
            }
        }
        return -1;
    }

    public boolean update(Pembayaran pb) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran = ?, tanggal_bayar = ?, nominal = ?, "
                + "metode = ?, status = ? WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pb.getIdPendaftaran());
            ps.setDate(2, pb.getTanggalBayar());
            ps.setBigDecimal(3, pb.getNominal());
            ps.setString(4, pb.getMetode());
            ps.setString(5, pb.getStatus());
            ps.setInt(6, pb.getIdPembayaran());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }
}
