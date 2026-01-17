package dao;

import model.Penyewa;
import Util.Koneksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import model.Kendaraan;

public class PenyewaDAO {

    public PenyewaDAO() {
    }

    // Mapping ResultSet ke objek Penyewa
    private Penyewa mapToPenyewa(ResultSet rs) throws SQLException {
        Penyewa p = new Penyewa();
        p.setUsername(rs.getString("username"));
        p.setNama(rs.getString("nama"));
        p.setAlamat(rs.getString("alamat"));
        p.setNoHp(rs.getString("no_hp"));
        return p;
    }
    
    // Kembalikan ID sewa yang dibuat
    public String insertPenyewaan(Penyewa p, Kendaraan k, int lamaSewa) {
        String sql = "INSERT INTO penyewaan (id_sewa, username, id_kendaraan, tgl_sewa, tgl_kembali) VALUES (?, ?, ?, ?, ?)";
        String idSewa = "S" + (System.currentTimeMillis() % 1000000); // ID pendek

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idSewa);
            ps.setString(2, p.getUsername());
            ps.setString(3, k.getIdKendaraan());
            ps.setDate(4, Date.valueOf(LocalDate.now()));
            ps.setDate(5, Date.valueOf(LocalDate.now().plusDays(lamaSewa)));

            int rows = ps.executeUpdate();
            if (rows > 0) {
                return idSewa; // kembalikan ID sewa
            } else {
                return null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }




    // Ambil semua penyewa
    public List<Penyewa> getAllUsername() {
        List<Penyewa> list = new ArrayList<>();
        String sql = "SELECT * FROM penyewa ORDER BY username";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapToPenyewa(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error getAllUsername: " + e.getMessage());
        }

        return list;
    }

    // Insert penyewa baru
    public boolean insert(Penyewa p) {
        if (p == null || p.getUsername() == null) {
            System.err.println("Penyewa atau username tidak boleh null!");
            return false;
        }

        String sql = "INSERT INTO penyewa (username, nama, alamat, no_hp) VALUES (?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getUsername());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getNoHp());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error insert Penyewa: " + e.getMessage());
            return false;
        }
    }

    // Update penyewa
    public boolean update(Penyewa p) {
        if (p == null || p.getUsername() == null) {
            System.err.println("Penyewa atau username tidak boleh null!");
            return false;
        }

        String sql = "UPDATE penyewa SET nama=?, alamat=?, no_hp=? WHERE username=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNama());
            ps.setString(2, p.getAlamat());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getUsername());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                System.out.println("Update gagal: username " + p.getUsername() + " tidak ditemukan.");
                return false;
            }
            return true;

        } catch (SQLException e) {
            System.err.println("Error update Penyewa: " + e.getMessage());
            return false;
        }
    }

    // Hapus penyewa
    public boolean delete(String username) {
        if (username == null) {
            System.err.println("Username tidak boleh null!");
            return false;
        }

        String sql = "DELETE FROM penyewa WHERE username=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                System.out.println("Hapus gagal: username " + username + " tidak ditemukan.");
                return false;
            }
            return true;

        } catch (SQLException e) {
            System.err.println("Error delete Penyewa: " + e.getMessage());
            return false;
        }
    }

    // Cari berdasarkan username
    public Penyewa findById(String username) {
        if (username == null) return null;

        String sql = "SELECT * FROM penyewa WHERE username=?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapToPenyewa(rs);
                } else {
                    System.out.println("Penyewa dengan username " + username + " tidak ditemukan.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Error findById Penyewa: " + e.getMessage());
        }

        return null;
    }

    // Alias supaya lebih mudah dipanggil
    public Penyewa getPenyewaById(String username) {
        return findById(username);
    }
}
