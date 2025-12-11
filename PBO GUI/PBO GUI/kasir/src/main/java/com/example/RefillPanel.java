package com.example;

import com.example.utils.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;

// 1. INHERITANCE: extends BasePage
public class RefillPanel extends BasePage {
    private JComboBox<String> cmbProduk;
    private JTextField txtJumlah;
    private HashMap<String, Integer> productMap;

    public RefillPanel() {
        super("Refill Stok Produk"); // Panggil constructor induk
        productMap = new HashMap<>();
        initComponents(); // Setup GUI
    }

    // 2. OVERRIDE: Implementasi tampilan GUI
    @Override
    protected void initComponents() {
        // Menggunakan Layout null (Absolute positioning) sesuai kode awal Anda
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(null); 
        
        JLabel lblPilih = new JLabel("Pilih Produk:");
        lblPilih.setBounds(20, 20, 100, 25);
        contentPanel.add(lblPilih);

        cmbProduk = new JComboBox<>();
        cmbProduk.setBounds(130, 20, 200, 25);
        contentPanel.add(cmbProduk);

        JLabel lblQty = new JLabel("Jumlah Masuk:");
        lblQty.setBounds(20, 60, 100, 25);
        contentPanel.add(lblQty);

        txtJumlah = new JTextField();
        txtJumlah.setBounds(130, 60, 200, 25);
        contentPanel.add(txtJumlah);

        JButton btnUpdate = new JButton("Update Stok");
        btnUpdate.setBounds(130, 100, 120, 30);
        contentPanel.add(btnUpdate);

        btnUpdate.addActionListener(e -> updateStok());

        // Masukkan panel konten ke tengah BasePage
        add(contentPanel, BorderLayout.CENTER);
    }

    // 3. OVERRIDE: Implementasi refresh data wajib
    @Override
    public void refreshData() {
        cmbProduk.removeAllItems();
        productMap.clear();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nama_produk FROM product ORDER BY nama_produk ASC")) {
            
            while (rs.next()) {
                String nama = rs.getString("nama_produk");
                int id = rs.getInt("id");
                cmbProduk.addItem(nama);
                productMap.put(nama, id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Gagal memuat data produk");
        }
    }

    private void updateStok() {
        String selectedName = (String) cmbProduk.getSelectedItem();
        if (selectedName == null || txtJumlah.getText().isEmpty()) {
            showMessage("Pilih produk dan isi jumlah!");
            return;
        }

        try {
            int productId = productMap.get(selectedName);
            int qtyAdd = Integer.parseInt(txtJumlah.getText());

            // Transaction Logic
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                
                String updateSql = "UPDATE product SET stok = stok + ? WHERE id = ?";
                try (PreparedStatement pst = conn.prepareStatement(updateSql)) {
                    pst.setInt(1, qtyAdd);
                    pst.setInt(2, productId);
                    pst.executeUpdate();
                }

                String logSql = "INSERT INTO riwayat_refill (id_produk, jumlah_masuk) VALUES (?, ?)";
                try (PreparedStatement pstLog = conn.prepareStatement(logSql)) {
                    pstLog.setInt(1, productId);
                    pstLog.setInt(2, qtyAdd);
                    pstLog.executeUpdate();
                }

                conn.commit();
                showMessage("Stok berhasil ditambahkan!");
                txtJumlah.setText("");
            }
        } catch (NumberFormatException e) {
            showMessage("Jumlah harus angka!");
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Database Error: " + e.getMessage());
        }
    }
}