package model;

/**
 * Item untuk JComboBox "Pendaftar" pada form pembayaran.
 * Tampil sebagai: "#8 - Known / Java-Intermediate-A".
 */
public class PendaftaranItem {
    private final int idPendaftaran;
    private final String namaPeserta;
    private final String namaKelas;

    public PendaftaranItem(int idPendaftaran, String namaPeserta, String namaKelas) {
        this.idPendaftaran = idPendaftaran;
        this.namaPeserta = namaPeserta;
        this.namaKelas = namaKelas;
    }

    public int getIdPendaftaran() { return idPendaftaran; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKelas() { return namaKelas; }

    @Override
    public String toString() {
        return "#" + idPendaftaran + " - " + namaPeserta + " / " + namaKelas;
    }
}
