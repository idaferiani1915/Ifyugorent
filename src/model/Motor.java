package model;

public class Motor extends Kendaraan { //inheritance
    private int cc; 

    public Motor(String id, String merk, String platNomor, int hargaSewa, String status, int cc) {
        super(id, merk, platNomor, hargaSewa, status, "Motor"); // jenis otomatis 'Motor'
        this.cc = cc;
    }

    // Getter & Setter
    public int getCc() { return cc; }
    public void setCc(int cc) { this.cc = cc; }

    @Override
    public void tampilData() { // polymorphism
        super.tampilData(); // menampilkan data Kendaraan
        System.out.println("CC           : " + cc);
    }
}
