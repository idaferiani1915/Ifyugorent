package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class Transaksi { 
    private String idTransaksi;
    private String idSewa;           
    private Penyewa penyewa;
    private Kendaraan kendaraan;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalKembali;
    private int totalBayar;
    private int denda;
    private int biayaLain;
    private int bayar;
    private int kembalian;
    private LocalDate tglTransaksi;


    public Transaksi() {}

    // Constructor 
    public Transaksi(String idTransaksi, String idSewa, Penyewa penyewa, Kendaraan kendaraan,
                     LocalDate tanggalPinjam, LocalDate tanggalKembali,
                     int totalBayar, int denda, int biayaLain,
                     int bayar, int kembalian, LocalDate tglTransaksi) {
        this.idTransaksi = idTransaksi;
        this.idSewa = idSewa;
        this.penyewa = penyewa;
        this.kendaraan = kendaraan;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalKembali = tanggalKembali;
        this.totalBayar = totalBayar;
        this.denda = denda;
        this.biayaLain = biayaLain;
        this.bayar = bayar;
        this.kembalian = kembalian;
        this.tglTransaksi = tglTransaksi;
    }

    // Constructor 
    public Transaksi(String idTransaksi, Penyewa penyewa, Kendaraan kendaraan, LocalDate tanggalPinjam, LocalDate tanggalKembali) {
        this.idTransaksi = idTransaksi;
        this.penyewa = penyewa;
        this.kendaraan = kendaraan;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalKembali = tanggalKembali;

        // Hitung total bayar otomatis
        if (kendaraan != null && tanggalPinjam != null && tanggalKembali != null) {
            long lamaHari = ChronoUnit.DAYS.between(tanggalPinjam, tanggalKembali) + 1;
            this.totalBayar = kendaraan.getHargaSewa() * (int) lamaHari;
        } else {
            this.totalBayar = 0;
        }

        this.denda = 0;
        this.biayaLain = 0;
        this.bayar = 0;
        this.kembalian = 0;
        this.tglTransaksi = LocalDate.now();
    }

    // Getter & Setter
    public String getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(String idTransaksi) { this.idTransaksi = idTransaksi; }

    public String getIdSewa() { return idSewa; }
    public void setIdSewa(String idSewa) { this.idSewa = idSewa; }

    public Penyewa getPenyewa() { return penyewa; }
    public void setPenyewa(Penyewa penyewa) { this.penyewa = penyewa; }

    public Kendaraan getKendaraan() { return kendaraan; }
    public void setKendaraan(Kendaraan kendaraan) { this.kendaraan = kendaraan; }

    public LocalDate getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(LocalDate tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

    public LocalDate getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(LocalDate tanggalKembali) { this.tanggalKembali = tanggalKembali; }

    public int getTotalBayar() { return totalBayar; }
    public void setTotalBayar(int totalBayar) { this.totalBayar = totalBayar; }

    public int getDenda() { return denda; }
    public void setDenda(int denda) { this.denda = denda; }

    public int getBiayaLain() { return biayaLain; }
    public void setBiayaLain(int biayaLain) { this.biayaLain = biayaLain; }

    public int getBayar() { return bayar; }
    public void setBayar(int bayar) { this.bayar = bayar; }

    public int getKembalian() { return kembalian; }
    public void setKembalian(int kembalian) { this.kembalian = kembalian; }

    public LocalDate getTglTransaksi() { return tglTransaksi; }
    public void setTglTransaksi(LocalDate tglTransaksi) { this.tglTransaksi = tglTransaksi; }

    // Alias supaya FormPenyewaan kompatibel
    public LocalDate getTanggalSewa() { return tanggalPinjam; }

    // Hitung total bayar jika diperlukan
    public void hitungTotalBayar() {
        if (kendaraan != null && tanggalPinjam != null && tanggalKembali != null) {
            long lamaHari = ChronoUnit.DAYS.between(tanggalPinjam, tanggalKembali) + 1;
            this.totalBayar = kendaraan.getHargaSewa() * (int) lamaHari;
        } else {
            this.totalBayar = 0;
        }
    }

    // Tampilkan data
    public void tampilData() {
        System.out.println("ID Transaksi     : " + idTransaksi);
        System.out.println("ID Sewa          : " + idSewa);
        System.out.println("Nama Penyewa     : " + (penyewa != null ? penyewa.getNama() : ""));
        System.out.println("Kendaraan        : " + (kendaraan != null ? kendaraan.getMerk() + " (" + kendaraan.getPlatNomor() + ")" : ""));
        System.out.println("Tanggal Pinjam   : " + tanggalPinjam);
        System.out.println("Tanggal Kembali  : " + tanggalKembali);
        System.out.println("Total Bayar      : Rp" + totalBayar);
        System.out.println("Denda            : Rp" + denda);
        System.out.println("Biaya Lain       : Rp" + biayaLain);
        System.out.println("Bayar            : Rp" + bayar);
        System.out.println("Kembalian        : Rp" + kembalian);
        System.out.println("Tanggal Transaksi: " + tglTransaksi);
    }
}
