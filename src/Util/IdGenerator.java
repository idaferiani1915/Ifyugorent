package Util;

import dao.KendaraanDAO;
import model.Kendaraan;

public class IdGenerator {

    public static String generateKendaraanId(String jenis) {
        KendaraanDAO dao = KendaraanDAO.getInstance();
        int maxId = dao.getMaxIdNumber(jenis); // ambil angka terbesar untuk jenis ini
        int nextId = maxId + 1;

        if (jenis.equalsIgnoreCase("Mobil")) {
            return String.format("MOB-%03d", nextId); // MOB-001, MOB-002, ...
        } else if (jenis.equalsIgnoreCase("Motor")) {
            return String.format("MOT-%03d", nextId); // MOT-001, MOT-002, ...
        } else {
            return String.format("UNK-%03d", nextId);
        }
    }
}
