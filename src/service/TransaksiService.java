package service;

import dao.TransaksiDAO;
import dao.KendaraanDAO;
import model.Transaksi;
import model.Kendaraan;

import java.time.temporal.ChronoUnit;
import java.util.List;

public class TransaksiService {

    private static TransaksiService instance;
    private TransaksiDAO transaksiDAO = TransaksiDAO.getInstance();
    private KendaraanDAO kendaraanDAO = KendaraanDAO.getInstance();

    private TransaksiService() { }

    public static TransaksiService getInstance() {
        if (instance == null) {
            instance = new TransaksiService();
        }
        return instance;
    }

    public boolean tambahTransaksi(Transaksi t) {

        // 1. Validasi dasar
        if (t == null || t.getKendaraan() == null ||
            t.getTanggalPinjam() == null || t.getTanggalKembali() == null) {
            System.out.println("Data transaksi tidak valid!");
            return false;
        }

        // 2. Ambil kendaraan
        Kendaraan k = kendaraanDAO.cariKendaraanById(
                t.getKendaraan().getIdKendaraan()
        );

        if (k == null) {
            System.out.println("Kendaraan tidak ditemukan!");
            return false;
        }

        // 3. Cek status
        if ("Disewa".equalsIgnoreCase(k.getStatus())) {
            System.out.println("Kendaraan sedang disewa!");
            return false;
        }

        // 4. Hitung lama sewa (1 hari MINIMAL)
        long lama = ChronoUnit.DAYS.between(
                t.getTanggalPinjam(),
                t.getTanggalKembali()
        ) + 1;

        if (lama <= 0) {
            System.out.println("Tanggal kembali harus setelah atau sama dengan tanggal pinjam!");
            return false;
        }

        // 5. Hitung total bayar
        int totalBayar = (int) (lama * k.getHargaSewa());
        t.setTotalBayar(totalBayar);

        // 6. Simpan transaksi
        boolean sukses = transaksiDAO.tambahTransaksi(t);

        if (sukses) {
            kendaraanDAO.updateStatusKendaraan(
                    k.getIdKendaraan(),
                    "Disewa"
            );
            System.out.println("Transaksi berhasil ditambahkan!");
        }

        return sukses;
    }


    public List<Transaksi> getAll() {
        return transaksiDAO.getAll();
    }

    public Transaksi cariById(String id) {
        return transaksiDAO.cariById(id);
    }

    public boolean hapusTransaksi(String id) {
        Transaksi t = transaksiDAO.cariById(id);
        if (t == null) return false;

        boolean sukses = transaksiDAO.hapusTransaksi(id);
        if (sukses) {
            kendaraanDAO.updateStatusKendaraan(
                    t.getKendaraan().getIdKendaraan(),
                    "Tersedia"
            );
        }
        return sukses;
    }

    public boolean updateTransaksi(Transaksi t) {
        if (t == null) return false;
        return transaksiDAO.updateTransaksi(t);
    }
}
