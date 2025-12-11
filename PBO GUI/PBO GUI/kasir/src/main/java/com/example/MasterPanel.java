package com.example;

import com.example.utils.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class MasterPanel extends BasePage {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtNama, txtHarga, txtStok;

    public MasterPanel() {
        super("Master Data Produk");
        initComponents();
    }

    @Override
    protected void initComponents() {
        // --- FORM INPUT ---
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Kelola Produk"));

        inputPanel.add(new JLabel("Nama Produk:"));
        txtNama = new JTextField();
        inputPanel.add(txtNama);

        inputPanel.add(new JLabel("Harga:"));
        txtHarga = new JTextField();
        inputPanel.add(txtHarga);

        inputPanel.add(new JLabel("Stok Awal:"));
        txtStok = new JTextField();
        inputPanel.add(txtStok);

        // --- PERBAIKAN TOMBOL HAPUS ---
        // Membuat tombol Hapus dengan tulisan yang jelas
        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBackground(Color.RED);       // Warna latar merah
        btnHapus.setForeground(Color.WHITE);     // Tulisan putih agar kontras
        btnHapus.setOpaque(true);                // Memastikan warna keluar (tergantung OS)
        btnHapus.setBorderPainted(false);        // Opsional: gaya flat
        
        JButton btnSimpan = new JButton("Simpan");

        // Memasukkan tombol ke panel (Gantikan new JLabel("") yang lama)
        inputPanel.add(btnHapus); 
        inputPanel.add(btnSimpan);

        add(inputPanel, BorderLayout.CENTER);

        // --- TABEL DATA ---
        String[] columns = {"ID", "Nama Produk", "Harga", "Stok"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        add(scrollPane, BorderLayout.SOUTH);

        // --- EVENT LISTENER ---
        btnSimpan.addActionListener(e -> simpanProduk());
        
        // Aksi tombol Hapus
        btnHapus.addActionListener(e -> hapusProduk());

        // Fitur: Klik tabel untuk mengisi form (memudahkan memilih yang mau dihapus)
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    txtNama.setText(model.getValueAt(selectedRow, 1).toString());
                    txtHarga.setText(model.getValueAt(selectedRow, 2).toString());
                    txtStok.setText(model.getValueAt(selectedRow, 3).toString());
                }
            }
        });
    }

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

    private void simpanProduk() {
        try {
            String query = "INSERT INTO product (nama_produk, harga, stok) VALUES (?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, txtNama.getText());
                pstmt.setDouble(2, Double.parseDouble(txtHarga.getText()));
                pstmt.setInt(3, Integer.parseInt(txtStok.getText()));
                
                pstmt.executeUpdate();
                showMessage("Berhasil disimpan!");
                
                clearForm();
                refreshData();
            }
        } catch (Exception ex) {
            showMessage("Error Simpan: " + ex.getMessage());
        }
    }

    // --- PERBAIKAN LOGIC HAPUS (MENGATASI ERROR FOREIGN KEY) ---
    private void hapusProduk() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Pilih produk di tabel yang ingin dihapus!");
            return;
        }

        int idProduk = (int) model.getValueAt(selectedRow, 0);
        String namaProduk = (String) model.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, 
            "PERINGATAN: Menghapus produk ini akan menghapus SEMUA riwayat transaksinya!\n" +
            "Yakin hapus: " + namaProduk + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = null;
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false); // Mulai Transaksi

                // 1. Hapus dulu riwayat refill (Anak)
                String sqlHapusHistory = "DELETE FROM riwayat_refill WHERE id_produk = ?";
                try (PreparedStatement pstH = conn.prepareStatement(sqlHapusHistory)) {
                    pstH.setInt(1, idProduk);
                    pstH.executeUpdate();
                }

                // 2. Baru hapus produk (Induk)
                String sqlHapusProduk = "DELETE FROM product WHERE id = ?";
                try (PreparedStatement pstP = conn.prepareStatement(sqlHapusProduk)) {
                    pstP.setInt(1, idProduk);
                    pstP.executeUpdate();
                }

                conn.commit(); // Simpan permanen
                showMessage("Produk berhasil dihapus!");
                clearForm();
                refreshData();

            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ex) {} // Batalkan jika error
                }
                e.printStackTrace();
                showMessage("Gagal menghapus: " + e.getMessage());
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
                }
            }
        }
    }

    private void clearForm() {
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        table.clearSelection();
    }
}