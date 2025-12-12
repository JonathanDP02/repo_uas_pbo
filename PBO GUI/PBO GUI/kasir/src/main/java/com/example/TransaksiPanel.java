package com.example;

import com.example.utils.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class TransaksiPanel extends BasePage {
    private JComboBox<String> cmbProduk;
    private JTextField txtQty;
    private JTable tableKeranjang;
    private DefaultTableModel modelKeranjang;
    private JLabel lblTotal;
    
    // Menyimpan data produk sementara untuk validasi stok dan harga
    private HashMap<String, Integer> mapIdProduk = new HashMap<>();
    private HashMap<String, Double> mapHargaProduk = new HashMap<>();
    private HashMap<String, Integer> mapStokProduk = new HashMap<>();

    // Class bantu untuk menyimpan item di keranjang sebelum disimpan ke DB
    private class CartItem {
        int idProduk;
        String nama;
        double harga;
        int qty;
        double subtotal;

        public CartItem(int id, String n, double h, int q) {
            this.idProduk = id; this.nama = n; this.harga = h; this.qty = q;
            this.subtotal = h * q;
        }
    }
    
    private ArrayList<CartItem> keranjang = new ArrayList<>();

    public TransaksiPanel() {
        super("Kasir & Cetak Struk");
        initComponents();
    }

    @Override
    protected void initComponents() {
        // --- 1. PANEL INPUT (Bagian Atas) ---
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input Pesanan"));

        inputPanel.add(new JLabel("Pilih Produk:"));
        cmbProduk = new JComboBox<>();
        inputPanel.add(cmbProduk);

        inputPanel.add(new JLabel("Jumlah Beli:"));
        txtQty = new JTextField();
        inputPanel.add(txtQty);

        JButton btnTambah = new JButton("Tambah ke Keranjang");
        inputPanel.add(new JLabel("")); // Spacer kosong
        inputPanel.add(btnTambah);

        add(inputPanel, BorderLayout.NORTH);

        // --- 2. TABEL KERANJANG (Bagian Tengah) ---
        String[] cols = {"Nama Produk", "Harga", "Qty", "Subtotal"};
        modelKeranjang = new DefaultTableModel(cols, 0);
        tableKeranjang = new JTable(modelKeranjang);
        add(new JScrollPane(tableKeranjang), BorderLayout.CENTER);

        // --- 3. PANEL TOTAL & BAYAR (Bagian Bawah) ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotal = new JLabel("Total: Rp 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        
        JButton btnReset = new JButton("Reset");
        btnReset.setBackground(Color.RED);
        btnReset.setForeground(Color.WHITE);

        JButton btnBayar = new JButton("Bayar & Cetak");
        btnBayar.setBackground(Color.GREEN);
        
        bottomPanel.add(btnReset);
        bottomPanel.add(Box.createHorizontalStrut(20)); // Jarak
        bottomPanel.add(lblTotal);
        bottomPanel.add(Box.createHorizontalStrut(10));
        bottomPanel.add(btnBayar);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- EVENTS ---
        btnTambah.addActionListener(e -> tambahKeKeranjang());
        btnReset.addActionListener(e -> resetKeranjang());
        btnBayar.addActionListener(e -> prosesBayar());
    }

    @Override
    public void refreshData() {
        cmbProduk.removeAllItems();
        mapIdProduk.clear();
        mapHargaProduk.clear();
        mapStokProduk.clear();
        
        // Ambil produk yang stoknya masih ada
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nama_produk, harga, stok FROM product WHERE stok > 0 ORDER BY nama_produk ASC")) {
            
            while (rs.next()) {
                String nama = rs.getString("nama_produk");
                int stok = rs.getInt("stok");
                
                // Tampilkan nama beserta sisa stok di ComboBox
                String label = nama + " (Sisa: " + stok + ")";
                cmbProduk.addItem(label);
                
                // Simpan data asli di map menggunakan key label yang sama
                mapIdProduk.put(label, rs.getInt("id"));
                mapHargaProduk.put(label, rs.getDouble("harga"));
                mapStokProduk.put(label, stok);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void tambahKeKeranjang() {
        String selectedLabel = (String) cmbProduk.getSelectedItem();
        if (selectedLabel == null) return;

        try {
            int qty = Integer.parseInt(txtQty.getText());
            int stokTersedia = mapStokProduk.get(selectedLabel);

            if (qty <= 0) {
                showMessage("Jumlah harus lebih dari 0!");
                return;
            }
            if (qty > stokTersedia) {
                showMessage("Stok tidak cukup! Hanya ada: " + stokTersedia);
                return;
            }

            // Ambil data asli dari map
            int id = mapIdProduk.get(selectedLabel);
            double harga = mapHargaProduk.get(selectedLabel);
            // Bersihkan nama dari info stok untuk tampilan struk, misal "Roti (Sisa: 5)" -> "Roti"
            String namaAsli = selectedLabel.split(" \\(Sisa:")[0];

            CartItem item = new CartItem(id, namaAsli, harga, qty);
            keranjang.add(item);
            modelKeranjang.addRow(new Object[]{namaAsli, harga, qty, item.subtotal});

            // Kurangi stok di memory sementara (agar tidak bisa input dobel melebihi stok)
            mapStokProduk.put(selectedLabel, stokTersedia - qty);

            hitungTotal();
            txtQty.setText(""); // Reset input
        } catch (NumberFormatException e) {
            showMessage("Masukkan angka yang benar!");
        }
    }

    private void hitungTotal() {
        double total = 0;
        for (CartItem item : keranjang) {
            total += item.subtotal;
        }
        lblTotal.setText("Total: Rp " + String.format("%,.0f", total));
    }

    private void resetKeranjang() {
        keranjang.clear();
        modelKeranjang.setRowCount(0);
        lblTotal.setText("Total: Rp 0");
        refreshData(); // Refresh stok dari database lagi
    }

    private void prosesBayar() {
        if (keranjang.isEmpty()) {
            showMessage("Keranjang kosong!");
            return;
        }

        double totalTransaksi = 0;
        for (CartItem item : keranjang) totalTransaksi += item.subtotal;

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // MULAI TRANSAKSI

            // 1. Simpan Header Transaksi
            String sqlHead = "INSERT INTO transaksi (total_harga) VALUES (?)";
            int idTransaksi = 0;
            
            // Return generated keys untuk mendapatkan ID Transaksi yang baru dibuat
            try (PreparedStatement pstHead = conn.prepareStatement(sqlHead, Statement.RETURN_GENERATED_KEYS)) {
                pstHead.setDouble(1, totalTransaksi);
                pstHead.executeUpdate();
                
                try (ResultSet rs = pstHead.getGeneratedKeys()) {
                    if (rs.next()) idTransaksi = rs.getInt(1);
                }
            }

            // 2. Simpan Detail & Kurangi Stok
            String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_produk, qty, subtotal) VALUES (?, ?, ?, ?)";
            String sqlStok = "UPDATE product SET stok = stok - ? WHERE id = ?";

            try (PreparedStatement pstDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement pstStok = conn.prepareStatement(sqlStok)) {
                
                for (CartItem item : keranjang) {
                    // Insert Detail
                    pstDetail.setInt(1, idTransaksi);
                    pstDetail.setInt(2, item.idProduk);
                    pstDetail.setInt(3, item.qty);
                    pstDetail.setDouble(4, item.subtotal);
                    pstDetail.executeUpdate();

                    // Update Stok
                    pstStok.setInt(1, item.qty);
                    pstStok.setInt(2, item.idProduk);
                    pstStok.executeUpdate();
                }
            }

            conn.commit(); // SIMPAN PERMANEN
            
            // 3. TAMPILKAN STRUK
            tampilkanStruk(idTransaksi, totalTransaksi);
            
            resetKeranjang(); // Bersihkan form setelah sukses

        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {} // Batalkan jika error
            e.printStackTrace();
            showMessage("Transaksi Gagal: " + e.getMessage());
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
        }
    }

    private void tampilkanStruk(int id, double total) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        sb.append("================================\n");
        sb.append("       TOKO JAVA MAJU JAYA      \n");
        sb.append("================================\n");
        sb.append("No Transaksi : ").append(id).append("\n");
        sb.append("Waktu        : ").append(sdf.format(new Date())).append("\n");
        sb.append("--------------------------------\n");
        sb.append(String.format("%-15s %3s %10s\n", "Item", "Qty", "Subtotal"));
        sb.append("--------------------------------\n");

        for (CartItem item : keranjang) {
            // Potong nama jika terlalu panjang agar struk rapi
            String nama = item.nama.length() > 15 ? item.nama.substring(0, 15) : item.nama;
            sb.append(String.format("%-15s %3d %10.0f\n", nama, item.qty, item.subtotal));
        }

        sb.append("--------------------------------\n");
        sb.append(String.format("TOTAL BAYAR    : Rp %,.0f\n", total));
        sb.append("================================\n");
        sb.append("      Terima Kasih Bosku!       \n");
        sb.append("================================\n");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12)); // Font mesin ketik
        textArea.setEditable(false);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Cetak Struk", JOptionPane.INFORMATION_MESSAGE);
    }
}