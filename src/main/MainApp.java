package main;

import model.*;
import service.TransaksiService;
import java.time.LocalDate;
import view.DashboardAdmin;
import javax.swing.UIManager;

public class MainApp {
    public static void main(String[] args) {

        // Ubah Look and Feel ke Windows
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Tampilkan GUI Dashboard
        java.awt.EventQueue.invokeLater(() -> {
            new DashboardAdmin().setVisible(true);
        });
    }
}
