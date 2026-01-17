package dao;

import model.Kendaraan;
import Util.Koneksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KendaraanDAO {

    private static KendaraanDAO instance;

    private KendaraanDAO() {}

    public static synchronized KendaraanDAO getInstance() {
        if (instance == null) instance = new KendaraanDAO();
        return instance;
    }

    // nggo nambahna kendaraan
    public boolean tambahKendaraan(Kendaraan k) {
        String sql = "INSERT INTO kendaraan (id_kendaraan, merk, plat_nomor, harga_sewa, status, jenis_kendaraan) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getIdKendaraan());
            ps.setString(2, k.getMerk());
            ps.setString(3, k.getPlatNomor());
            ps.setInt(4, k.getHargaSewa());
            ps.setString(5, k.getStatus());
            ps.setString(6, k.getJenis());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error tambahKendaraan: " + e.getMessage());
            return false;
        }
    }

    // Ambil semua kendaraan
    public List<Kendaraan> getAllKendaraan() {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT * FROM kendaraan";

        try (Connection conn = Koneksi.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Kendaraan k = new Kendaraan(
                        rs.getString("id_kendaraan"),
                        rs.getString("merk"),
                        rs.getString("plat_nomor"),
                        rs.getInt("harga_sewa"),
                        rs.getString("status"),
                        rs.getString("jenis_kendaraan")
                );
                list.add(k);
            }

        } catch (SQLException e) {
            System.out.println("Error getAllKendaraan: " + e.getMessage());
        }

        return list;
    }

    // Cari kendaraan berdasarkan ID
    public Kendaraan cariKendaraanById(String id) {
        String sql = "SELECT * FROM kendaraan WHERE id_kendaraan=?";
        Kendaraan k = null;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    k = new Kendaraan(
                            rs.getString("id_kendaraan"),
                            rs.getString("merk"),
                            rs.getString("plat_nomor"),
                            rs.getInt("harga_sewa"),
                            rs.getString("status"),
                            rs.getString("jenis_kendaraan")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error cariKendaraanById: " + e.getMessage());
        }

        return k;
    }

    // Update smuah data kendaraan
    public boolean updateKendaraan(Kendaraan k) {
        String sql = "UPDATE kendaraan SET merk=?, plat_nomor=?, harga_sewa=?, status=?, jenis_kendaraan=? WHERE id_kendaraan=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getMerk());
            ps.setString(2, k.getPlatNomor());
            ps.setInt(3, k.getHargaSewa());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getJenis());
            ps.setString(6, k.getIdKendaraan());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updateKendaraan: " + e.getMessage());
            return false;
        }
    }

    // Hapus kendaraan
    public boolean hapusKendaraan(String id) {
        String sql = "DELETE FROM kendaraan WHERE id_kendaraan=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error hapusKendaraan: " + e.getMessage());
            return false;
        }
    }

    // Update status kendaraan saja
    public boolean updateStatusKendaraan(String id, String status) {
        String sql = "UPDATE kendaraan SET status=? WHERE id_kendaraan=?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updateStatusKendaraan: " + e.getMessage());
            return false;
        }
    }
    
    public int getMaxIdNumber(String jenis) {
    String prefix = jenis.equalsIgnoreCase("Mobil") ? "MOB-" : "MOT-";
    String sql = "SELECT id_kendaraan FROM kendaraan WHERE id_kendaraan LIKE ? ORDER BY id_kendaraan DESC LIMIT 1";
    try (Connection conn = Koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, prefix + "%");
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String lastId = rs.getString("id_kendaraan"); // misal "MOB-007"
                return Integer.parseInt(lastId.substring(prefix.length())); // ambil 007 → 7
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0; 
}

}
