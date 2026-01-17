package dao;

import model.Transaksi;
import model.Penyewa;
import model.Kendaraan;
import Util.Koneksi;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    private static TransaksiDAO instance;

    private TransaksiDAO() {}

    public static synchronized TransaksiDAO getInstance() {
        if (instance == null) instance = new TransaksiDAO();
        return instance;
    }

    // Generate ID transaksi otomatis
    private String generateIdTransaksi(Connection conn) throws SQLException {
        String tanggal = LocalDate.now().toString().replace("-", ""); // YYYYMMDD
        String sql = "SELECT id_transaksi FROM transaksi WHERE id_transaksi LIKE ? ORDER BY id_transaksi DESC LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "TRX" + tanggal + "%");
            ResultSet rs = ps.executeQuery();
            int urut = 1;
            if (rs.next()) {
                String lastId = rs.getString("id_transaksi");
                urut = Integer.parseInt(lastId.substring(lastId.length() - 4)) + 1;
            }
            return String.format("TRX%s%04d", tanggal, urut);
        }
    }

    // Tambah transaksi
    public boolean tambahTransaksi(Transaksi t) {
        String sqlSewa = "SELECT id_sewa, id_kendaraan FROM penyewaan WHERE username = ? ORDER BY tgl_sewa DESC LIMIT 1";
        String sqlTransaksi = "INSERT INTO transaksi (id_transaksi, id_sewa, total, denda, biaya_lain, bayar, kembalian, tgl_transaksi) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement psSewa = conn.prepareStatement(sqlSewa)) {

            psSewa.setString(1, t.getPenyewa().getUsername());
            ResultSet rs = psSewa.executeQuery();
            if (!rs.next()) {
                System.out.println("Error: Penyewa belum melakukan sewa.");
                return false;
            }
            String idSewa = rs.getString("id_sewa");

            String idTransaksi = generateIdTransaksi(conn);

            try (PreparedStatement psTrans = conn.prepareStatement(sqlTransaksi)) {
                psTrans.setString(1, idTransaksi);
                psTrans.setString(2, idSewa);
                psTrans.setInt(3, t.getTotalBayar());
                psTrans.setInt(4, t.getDenda());
                psTrans.setInt(5, t.getBiayaLain());
                psTrans.setInt(6, t.getBayar());
                psTrans.setInt(7, t.getKembalian());
                psTrans.setDate(8, Date.valueOf(t.getTglTransaksi()));

                return psTrans.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Ambil semua transaksi
    public List<Transaksi> getAll() {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.*, s.username, s.nama, s.alamat, s.no_hp, " +
                     "k.id_kendaraan, k.merk, k.plat_nomor, k.harga_sewa, k.status, k.jenis_kendaraan " +
                     "FROM transaksi t " +
                     "JOIN penyewaan p ON t.id_sewa = p.id_sewa " +
                     "JOIN penyewa s ON p.username = s.username " +
                     "JOIN kendaraan k ON p.id_kendaraan = k.id_kendaraan";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Penyewa p = new Penyewa();
                p.setUsername(rs.getString("username"));
                p.setNama(rs.getString("nama"));
                p.setAlamat(rs.getString("alamat"));
                p.setNoHp(rs.getString("no_hp"));

                Kendaraan k = new Kendaraan(
                        rs.getString("id_kendaraan"),
                        rs.getString("merk"),
                        rs.getString("plat_nomor"),
                        rs.getInt("harga_sewa"),
                        rs.getString("status"),
                        rs.getString("jenis_kendaraan")
                );

                Transaksi t = new Transaksi(
                        rs.getString("id_transaksi"),
                        p,
                        k,
                        rs.getDate("tgl_transaksi").toLocalDate(),
                        rs.getDate("tgl_transaksi").toLocalDate()
                );

                t.setTotalBayar(rs.getInt("total"));
                t.setDenda(rs.getInt("denda"));
                t.setBiayaLain(rs.getInt("biaya_lain"));
                t.setBayar(rs.getInt("bayar"));
                t.setKembalian(rs.getInt("kembalian"));

                list.add(t);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Cari transaksi berdasarkan ID
    public Transaksi cariById(String id) {
        String sql = "SELECT t.*, s.username, s.nama, s.alamat, s.no_hp, " +
                     "k.id_kendaraan, k.merk, k.plat_nomor, k.harga_sewa, k.status, k.jenis_kendaraan " +
                     "FROM transaksi t " +
                     "JOIN penyewaan p ON t.id_sewa = p.id_sewa " +
                     "JOIN penyewa s ON p.username = s.username " +
                     "JOIN kendaraan k ON p.id_kendaraan = k.id_kendaraan " +
                     "WHERE t.id_transaksi = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Penyewa p = new Penyewa();
                    p.setUsername(rs.getString("username"));
                    p.setNama(rs.getString("nama"));
                    p.setAlamat(rs.getString("alamat"));
                    p.setNoHp(rs.getString("no_hp"));

                    Kendaraan k = new Kendaraan(
                            rs.getString("id_kendaraan"),
                            rs.getString("merk"),
                            rs.getString("plat_nomor"),
                            rs.getInt("harga_sewa"),
                            rs.getString("status"),
                            rs.getString("jenis_kendaraan")
                    );

                    Transaksi t = new Transaksi(
                            rs.getString("id_transaksi"),
                            p,
                            k,
                            rs.getDate("tgl_transaksi").toLocalDate(),
                            rs.getDate("tgl_transaksi").toLocalDate()
                    );

                    t.setTotalBayar(rs.getInt("total"));
                    t.setDenda(rs.getInt("denda"));
                    t.setBiayaLain(rs.getInt("biaya_lain"));
                    t.setBayar(rs.getInt("bayar"));
                    t.setKembalian(rs.getInt("kembalian"));

                    return t;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Hapus transaksi
    public boolean hapusTransaksi(String id) {
        String sql = "DELETE FROM transaksi WHERE id_transaksi=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update transaksi
    public boolean updateTransaksi(Transaksi t) {
        String sql = "UPDATE transaksi SET id_sewa=?, total=?, denda=?, biaya_lain=?, bayar=?, kembalian=?, tgl_transaksi=? WHERE id_transaksi=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getIdSewa());
            ps.setInt(2, t.getTotalBayar());
            ps.setInt(3, t.getDenda());
            ps.setInt(4, t.getBiayaLain());
            ps.setInt(5, t.getBayar());
            ps.setInt(6, t.getKembalian());
            ps.setDate(7, Date.valueOf(t.getTglTransaksi()));
            ps.setString(8, t.getIdTransaksi());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
