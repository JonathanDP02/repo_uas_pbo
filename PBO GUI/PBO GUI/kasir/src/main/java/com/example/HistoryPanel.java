package com.example;

import com.example.utils.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class HistoryPanel extends BasePage {
    private JTable table;
    private DefaultTableModel model;

    public HistoryPanel() {
        super("Riwayat Log & Transaksi");
        initComponents();
    }

    @Override
    protected void initComponents() {
        String[] cols = {"Waktu", "Nama Produk", "Aktivitas", "Qty"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        
        // QUERY UNION: Menggabungkan Refill (Masuk) dan Penjualan (Keluar)
        // Kita beri label 'Refill Stok' dan 'Penjualan' agar user tahu bedanya
        String query = 
            "SELECT r.tanggal, p.nama_produk, 'Refill Stok' as aktivitas, r.jumlah_masuk as qty " +
            "FROM riwayat_refill r " +
            "JOIN product p ON r.id_produk = p.id " +
            
            "UNION ALL " +
            
            "SELECT t.tanggal, p.nama_produk, 'Penjualan' as aktivitas, d.qty " +
            "FROM detail_transaksi d " +
            "JOIN transaksi t ON d.id_transaksi = t.id " +
            "JOIN product p ON d.id_produk = p.id " +
            
            "ORDER BY tanggal DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getTimestamp("tanggal"),
                    rs.getString("nama_produk"),
                    rs.getString("aktivitas"),
                    rs.getInt("qty")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Gagal memuat history: " + e.getMessage());
        }
    }
}