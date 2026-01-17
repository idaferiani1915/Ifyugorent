/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

import model.*;
import service.KendaraanService;
import service.TransaksiService;
import dao.PenyewaDAO;
import dao.TransaksiDAO;

import javax.swing.*;
import java.time.LocalDate;
import java.util.UUID;
/**
 *
 * @author MyBook Z Series
 */
public class DialogPenyewaan extends javax.swing.JDialog {
    private PenyewaDAO dao = new PenyewaDAO();
    
    /**
     * Creates new form DialogPenyewaan
     */
    public DialogPenyewaan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(null);
        
        loadKendaraanComboBox();
        loadUsernameComboBox();
    }
    private void loadKendaraanComboBox() {
        cbKendaraanDisewa.removeAllItems();
        cbKendaraanDisewa.addItem("Pilih");
        for (Kendaraan k : KendaraanService.getInstance().getSemuaKendaraan()) {
            cbKendaraanDisewa.addItem(k.getIdKendaraan() + " - " + k.getMerk());
        }
    }
    
    private void loadUsernameComboBox() {
        cbUsername.removeAllItems();
        cbUsername.addItem("Pilih Username");

        for (Penyewa p : dao.getAllUsername()) {
            cbUsername.addItem(p.getUsername());
        }
    }

    
    private void sewaKendaraan() {
        try {
            // Validasi username
            String usernameDipilih = cbUsername.getSelectedItem().toString();
            if (usernameDipilih.equals("Pilih Username")) {
                JOptionPane.showMessageDialog(this, "Pilih username dulu!");
                return;
            }

            // Validasi lama sewa
            if (txtLamaSewa.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lama sewa harus diisi!");
                return;
            }

            int lamaSewa;
            try {
                lamaSewa = Integer.parseInt(txtLamaSewa.getText());
                if (lamaSewa <= 0) {
                    JOptionPane.showMessageDialog(this, "Lama sewa harus > 0!");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Lama sewa harus angka!");
                return;
            }

            // Ambil penyewa
            Penyewa p = dao.getPenyewaById(usernameDipilih);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Penyewa tidak ditemukan!");
                return;
            }

            // Ambil kendaraan
            String kendaraanItem = cbKendaraanDisewa.getSelectedItem().toString();
            if (kendaraanItem.equals("Pilih")) {
                JOptionPane.showMessageDialog(this, "Pilih kendaraan yang valid!");
                return;
            }

            String kendaraanId = kendaraanItem.split(" - ")[0];
            Kendaraan k = KendaraanService.getInstance().getKendaraanById(kendaraanId);

            if (k == null || k.getStatus().equalsIgnoreCase("Disewa")) {
                JOptionPane.showMessageDialog(this, "Kendaraan tidak tersedia!");
                return;
            }

            // Buat transaksi
            Transaksi t = new Transaksi(
                    UUID.randomUUID().toString(),
                    p,
                    k,
                    LocalDate.now(),
                    LocalDate.now().plusDays(lamaSewa)
            );

            TransaksiService.getInstance().tambahTransaksi(t);

            // Update status kendaraan
            k.setStatus("Disewa");
            KendaraanService.getInstance().updateKendaraan(k);

            // Tampilkan rincian
            double total = lamaSewa * k.getHargaSewa();
            jTextArea1.setText(
                    "=== RINCIAN PENYEWAAN ===\n" +
                    "Penyewa: " + p.getNama() + "\n" +
                    "Kendaraan: " + k.getMerk() + "\n" +
                    "Lama Sewa: " + lamaSewa + " hari\n" +
                    "Harga/hari: Rp" + k.getHargaSewa() + "\n" +
                    "TOTAL: Rp" + total
            );

            JOptionPane.showMessageDialog(this, "Transaksi berhasil!");

            loadKendaraanComboBox();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error transaksi: " + ex.getMessage());
        }
    }
    
    private void konfirmasiData() {
        try {
            Penyewa p = getPenyewaFromCombo();
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Penyewa tidak ditemukan!");
                return;
            }

            if (txtLamaSewa.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Isi lama sewa dulu!");
                return;
            }

            int lamaSewa = Integer.parseInt(txtLamaSewa.getText());
            if (lamaSewa <= 0) {
                JOptionPane.showMessageDialog(this, "Lama sewa harus lebih dari 0!");
                return;
            }

            String item = cbKendaraanDisewa.getSelectedItem().toString();
            if (item.equals("Pilih")) {
                JOptionPane.showMessageDialog(this, "Pilih kendaraan dulu!");
                return;
            }

            String idKendaraan = item.split(" - ")[0];
            Kendaraan k = KendaraanService.getInstance().getKendaraanById(idKendaraan);

            if (k == null) {
                JOptionPane.showMessageDialog(this, "Kendaraan tidak ditemukan!");
                return;
            }

            if (k.getStatus().equalsIgnoreCase("Disewa")) {
                JOptionPane.showMessageDialog(this, "Kendaraan sedang disewa!");
                return;
            }

            // tampilkan preview
            double total = lamaSewa * k.getHargaSewa();

            jTextArea1.setText(
                "=== KONFIRMASI PENYEWAAN ===\n" +
                "Nama Penyewa: " + p.getNama() + "\n" +
                "Kendaraan: " + k.getMerk() + "\n" +
                "Lama Sewa: " + lamaSewa + " hari\n" +
                "Harga/hari: Rp" + k.getHargaSewa() + "\n" +
                "Total Biaya: Rp" + total + "\n\n" +
                "Silakan cek kembali datanya. \nJika sudah benar, klik SEWA."
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error konfirmasi: " + e.getMessage());
        }
    }


    private void prosesSewa() {
    try {
        Penyewa p = getPenyewaFromCombo();
        int lamaSewa = Integer.parseInt(txtLamaSewa.getText());

        String item = cbKendaraanDisewa.getSelectedItem().toString();
        if (item.equals("Pilih")) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan!");
            return;
        }

        String idKendaraan = item.split(" - ")[0];
        Kendaraan k = KendaraanService.getInstance().getKendaraanById(idKendaraan);

        // 1️⃣ BUAT PENYEWAAN (WAJIB)
        PenyewaDAO penyewaanDAO = new PenyewaDAO();
        String idSewa = penyewaanDAO.insertPenyewaan(p, k, lamaSewa);

        if (idSewa == null) {
            JOptionPane.showMessageDialog(this, "Gagal membuat penyewaan.");
            return;
        }

        // 2️⃣ BUAT TRANSAKSI
        Transaksi t = new Transaksi(
            null,
            p,
            k,
            LocalDate.now(),
            LocalDate.now().plusDays(lamaSewa)
        );
        t.setIdSewa(idSewa);

        boolean sukses = TransaksiService.getInstance().tambahTransaksi(t);

        if (sukses) {
            JOptionPane.showMessageDialog(this, "Transaksi berhasil!");
            loadKendaraanComboBox();
            jTextArea1.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Transaksi gagal!");
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
    }
}



    
    private Penyewa getPenyewaFromCombo() {
        String username = cbUsername.getSelectedItem().toString();
        PenyewaDAO dao = new PenyewaDAO();
        Penyewa p = dao.getPenyewaById(username);

        if (p == null) {
            throw new RuntimeException("Data penyewa tidak ditemukan!");
        }

        return p;
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jLabel4 = new javax.swing.JLabel();
        cbKendaraanDisewa = new javax.swing.JComboBox<>();
        txtLamaSewa = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        BtnKonfirmasi = new javax.swing.JButton();
        BtnSewa = new javax.swing.JButton();
        BtnEdit = new javax.swing.JButton();
        cbUsername = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED), "Form Penyewaan", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 1, 24))); // NOI18N

        jLabel1.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel1.setText("Username");

        jPanel2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        jTextArea1.setEditable(false);
        jTextArea1.setColumns(20);
        jTextArea1.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jTextArea1.setRows(5);
        jScrollPane1.setViewportView(jTextArea1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 474, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 389, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel4.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel4.setText("Pilih kendaraan yang disewa");

        cbKendaraanDisewa.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        cbKendaraanDisewa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih", "H100C", "S105M", "T248C" }));

        txtLamaSewa.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        txtLamaSewa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtLamaSewaActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        jLabel5.setText("Lama Sewa/Hari");

        BtnKonfirmasi.setBackground(new java.awt.Color(52, 152, 219));
        BtnKonfirmasi.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnKonfirmasi.setText("Konfirmasi");
        BtnKonfirmasi.setBorderPainted(false);
        BtnKonfirmasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKonfirmasiActionPerformed(evt);
            }
        });

        BtnSewa.setBackground(new java.awt.Color(76, 175, 80));
        BtnSewa.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnSewa.setText("Sewa Sekarang");
        BtnSewa.setBorderPainted(false);
        BtnSewa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSewaActionPerformed(evt);
            }
        });

        BtnEdit.setBackground(new java.awt.Color(255, 152, 0));
        BtnEdit.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        BtnEdit.setText("Edit");
        BtnEdit.setBorderPainted(false);
        BtnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnEditActionPerformed(evt);
            }
        });

        cbUsername.setFont(new java.awt.Font("Arial", 0, 18)); // NOI18N
        cbUsername.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(cbKendaraanDisewa, javax.swing.GroupLayout.Alignment.LEADING, 0, 404, Short.MAX_VALUE)
                        .addComponent(txtLamaSewa, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(cbUsername, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(BtnKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(36, 36, 36)
                        .addComponent(BtnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 67, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(46, 46, 46))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(BtnSewa, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(182, 182, 182))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(cbUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtLamaSewa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbKendaraanDisewa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnSewa, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(32, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtLamaSewaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtLamaSewaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtLamaSewaActionPerformed

    private void BtnKonfirmasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKonfirmasiActionPerformed
        konfirmasiData();
    }//GEN-LAST:event_BtnKonfirmasiActionPerformed

    private void BtnSewaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSewaActionPerformed
        prosesSewa();
    }//GEN-LAST:event_BtnSewaActionPerformed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        jTextArea1.setText("");
    }//GEN-LAST:event_BtnEditActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnEdit;
    private javax.swing.JButton BtnKonfirmasi;
    private javax.swing.JButton BtnSewa;
    private javax.swing.JComboBox<String> cbKendaraanDisewa;
    private javax.swing.JComboBox<String> cbUsername;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField txtLamaSewa;
    // End of variables declaration//GEN-END:variables
}
