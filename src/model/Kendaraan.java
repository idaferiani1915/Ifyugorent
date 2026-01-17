package model;


public class Kendaraan {
    private String id; //enkapsulasi
    private String merk;
    private String platNomor;
    private int hargaSewa;
    private String status;
    private String jenis;

    //construktor
    public Kendaraan() {}

    public Kendaraan(String id, String merk, String platNomor, int hargaSewa, String status, String jenis) {
        this.id = id;
        this.merk = merk;
        this.platNomor = platNomor;
        this.hargaSewa = hargaSewa;
        this.status = status;
        this.jenis = jenis;
    }

    // Getter & Setter (construktor e kie)
    public String getIdKendaraan() { return id; }
    public void setIdKendaraan(String id) { this.id = id; }

    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }

    public String getPlatNomor() { return platNomor; }
    public void setPlatNomor(String platNomor) { this.platNomor = platNomor; }

    public int getHargaSewa() { return hargaSewa; }
    public void setHargaSewa(int hargaSewa) { this.hargaSewa = hargaSewa; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    // Method tampilData
    public void tampilData() {
        System.out.println("ID Kendaraan : " + id);
        System.out.println("Jenis        : " + jenis);
        System.out.println("Merk         : " + merk);
        System.out.println("Plat Nomor   : " + platNomor);
        System.out.println("Harga Sewa   : " + hargaSewa);
        System.out.println("Status       : " + status);
    }
}
