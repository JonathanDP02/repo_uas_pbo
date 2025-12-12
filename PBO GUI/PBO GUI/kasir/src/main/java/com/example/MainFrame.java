package com.example;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private Map<String, BasePage> pages;

    public MainFrame() {
        setTitle("Sistem Toko & Kasir Java OOP");
        setSize(1000, 650); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        // Menggunakan BorderLayout
        setLayout(new BorderLayout());

        // --- 1. SETUP PANEL KONTEN (TENGAH) ---
        pages = new HashMap<>();
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Menambahkan Halaman-halaman
        addPage("transaksi", new TransaksiPanel()); // Halaman Kasir (Pastikan file TransaksiPanel.java sudah ada)
        addPage("master", new MasterPanel());
        addPage("refill", new RefillPanel());
        addPage("history", new HistoryPanel());

        add(mainPanel, BorderLayout.CENTER);

        // --- 2. SETUP PANEL MENU (ATAS) ---
        // Ganti GridLayout menjadi (1 baris, 4 kolom) agar menyamping
        JPanel menuPanel = new JPanel(new GridLayout(1, 4, 10, 10)); 
        
        // Atur tinggi menu menjadi 60 pixel, lebar mengikuti layar (0)
        menuPanel.setPreferredSize(new Dimension(0, 60)); 
        menuPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); // Memberi jarak pinggir

        // Membuat Tombol Menu
        createMenuButton(menuPanel, "Kasir (Jual)", "transaksi");
        createMenuButton(menuPanel, "Master Data", "master");
        createMenuButton(menuPanel, "Refill Stok", "refill");
        createMenuButton(menuPanel, "History Log", "history");

        // POSISI DIUBAH KE ATAS (NORTH)
        add(menuPanel, BorderLayout.NORTH);
    }

    private void addPage(String key, BasePage page) {
        pages.put(key, page);
        mainPanel.add(page, key);
    }

    private void createMenuButton(JPanel panel, String label, String key) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Arial", Font.BOLD, 12)); // Ukuran font disesuaikan
        btn.setFocusPainted(false); // Menghilangkan garis fokus agar lebih bersih
        btn.addActionListener(e -> {
            BasePage selectedPage = pages.get(key);
            if (selectedPage != null) {
                selectedPage.refreshData(); // Refresh data saat pindah
            }
            cardLayout.show(mainPanel, key);
        });
        panel.add(btn);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}