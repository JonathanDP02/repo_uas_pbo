package com.example;

import com.example.utils.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

// INHERITANCE: MasterPanel adalah BasePage
public class MasterPanel extends BasePage {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtNama, txtHarga, txtStok;

    public MasterPanel() {
        super("Master Data Produk"); // Memanggil constructor induk
        initComponents(); // Memanggil method abstract yang di-override
    }

    // OVERRIDE: Mengisi detail spesifik halaman ini
    @Override
    protected void initComponents() {
        // Form Input
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Tambah Produk Baru"));

        inputPanel.add(new JLabel("Nama Produk:"));
        txtNama = new JTextField();
        inputPanel.add(txtNama);

        inputPanel.add(new JLabel("Harga:"));
        txtHarga = new JTextField();
        inputPanel.add(txtHarga);

        inputPanel.add(new JLabel("Stok Awal:"));
        txtStok = new JTextField();
        inputPanel.add(txtStok);

        JButton btnSimpan = new JButton("Simpan");
        inputPanel.add(new JLabel("")); 
        inputPanel.add(btnSimpan);

        add(inputPanel, BorderLayout.CENTER); // Ubah layout sedikit agar muat

        // Tabel Data (Ditaruh di bawah)
        String[] columns = {"ID", "Nama Produk", "Harga", "Stok"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 300)); // Set tinggi tabel
        add(scrollPane, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpanProduk());
    }

    // OVERRIDE dari Interface PagePanel (via BasePage)
    @Override
    public void refreshData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM product ORDER BY id ASC")) {
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nama_produk"),
                    rs.getDouble("harga"),
                    rs.getInt("stok")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // OVERLOADING: Contoh method simpan dengan parameter (opsional, jika ingin direct save)
    public void simpanProduk(String nama, double harga, int stok) {
        // Logika simpan manual...
    }

    private void simpanProduk() {
        try {
            String query = "INSERT INTO product (nama_produk, harga, stok) VALUES (?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, txtNama.getText());
                pstmt.setDouble(2, Double.parseDouble(txtHarga.getText()));
                pstmt.setInt(3, Integer.parseInt(txtStok.getText()));
                
                pstmt.executeUpdate();
                showMessage("Berhasil disimpan!"); // Pakai method dari BasePage
                
                txtNama.setText(""); txtHarga.setText(""); txtStok.setText("");
                refreshData();
            }
        } catch (Exception ex) {
            showMessage("Error: " + ex.getMessage());
        }
    }
}