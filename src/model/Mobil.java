package model;

public class Mobil extends Kendaraan {

  
    private String tipe;      
    private Integer kapasitas; // pakai Integer supaya bisa null

    public Mobil(String id, String merk, String platNomor, int hargaSewa, String status, String tipe, Integer kapasitas) {
        super(id, merk, platNomor, hargaSewa, status, "Mobil"); 
        this.tipe = tipe;
        this.kapasitas = kapasitas;
    }

    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }

    public Integer getKapasitas() { return kapasitas; }
    public void setKapasitas(Integer kapasitas) { this.kapasitas = kapasitas; }

    //polymorphism
    @Override
    public void tampilData() {
        super.tampilData(); 
        System.out.println("Tipe         : " + tipe);
        System.out.println("Kapasitas    : " + (kapasitas != null ? kapasitas : "-"));
    }
}
