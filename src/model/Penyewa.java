package model;

public class Penyewa {
    private String username;
    private String nama;
    private String alamat;
    private String noHp;

    
    public Penyewa() {
    }

    
    public Penyewa(String username, String nama, String alamat, String noHp) {
        this.username = username;
        this.nama = nama;
        this.alamat = alamat;
        this.noHp = noHp;
    }

    // getters & setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }
}
