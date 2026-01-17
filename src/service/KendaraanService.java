package service;

import dao.KendaraanDAO;
import model.Kendaraan;

import java.util.List;

public class KendaraanService {

    private static KendaraanService instance;
    private KendaraanDAO dao;

    private KendaraanService() {
        dao = KendaraanDAO.getInstance();
    }

    public static synchronized KendaraanService getInstance() {
        if (instance == null) instance = new KendaraanService();
        return instance;
    }

    public boolean tambahKendaraan(Kendaraan k) {
        return dao.tambahKendaraan(k);
    }

    public List<Kendaraan> getSemuaKendaraan() {
        return dao.getAllKendaraan();
    }

    public Kendaraan getKendaraanById(String id) {
        return dao.cariKendaraanById(id);
    }

    public boolean updateKendaraan(Kendaraan k) {
        return dao.updateKendaraan(k);
    }

    public boolean hapusKendaraan(String id) {
        return dao.hapusKendaraan(id);
    }
}
