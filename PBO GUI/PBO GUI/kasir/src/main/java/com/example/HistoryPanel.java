package com.example;

import com.example.utils.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

// 1. INHERITANCE: extends BasePage
public class HistoryPanel extends BasePage {
    private JTable table;
    private DefaultTableModel model;

    public HistoryPanel() {
        super("Riwayat Log & Transaksi"); // Panggil constructor induk
        initComponents();
    }

    // 2. OVERRIDE: Setup GUI
    @Override
    protected void initComponents() {
        String[] cols = {"Tanggal", "Nama Produk", "Aktivitas", "Qty/Nominal"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        
        // Tambahkan tabel ke tengah layout (BasePage menggunakan BorderLayout)
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // 3. OVERRIDE: Logic load data
    @Override
    public void refreshData() {
        model.setRowCount(0);
        // Query menggabungkan riwayat refill. 
        // Jika nanti ada tabel transaksi penjualan, bisa di-UNION di sini.
        String query = "SELECT r.tanggal, p.nama_produk, 'Refill Stok' as aktivitas, r.jumlah_masuk " +
                       "FROM riwayat_refill r " +
                       "JOIN product p ON r.id_produk = p.id " +
                       "ORDER BY r.tanggal DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getTimestamp("tanggal"),
                    rs.getString("nama_produk"),
                    rs.getString("aktivitas"),
                    rs.getInt("jumlah_masuk")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Gagal memuat history: " + e.getMessage());
        }
    }
}