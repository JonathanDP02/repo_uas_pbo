package com.example;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private JPanel mainPanel;
    private CardLayout cardLayout;
    
    // POLYMORPHISM: Map menyimpan 'BasePage', tapi isinya bisa MasterPanel, RefillPanel, dll.
    private Map<String, BasePage> pages; 

    public MainFrame() {
        setTitle("Sistem Toko Java OOP");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Init Collection
        pages = new HashMap<>();
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Menambahkan Halaman (Objek anak dimasukkan ke variabel induk/interface)
        addPage("master", new MasterPanel());
        addPage("refill", new RefillPanel()); // Asumsi RefillPanel sudah diupdate extends BasePage
        addPage("history", new HistoryPanel()); // Asumsi HistoryPanel sudah diupdate extends BasePage

        add(mainPanel, BorderLayout.CENTER);

        // Panel Menu Samping
        JPanel menuPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        menuPanel.setPreferredSize(new Dimension(200, 0));
        
        createMenuButton(menuPanel, "Master Data", "master");
        createMenuButton(menuPanel, "Refill Stok", "refill");
        createMenuButton(menuPanel, "History", "history");

        add(menuPanel, BorderLayout.WEST);
    }

    // Helper untuk menambah halaman ke map dan panel
    private void addPage(String key, BasePage page) {
        pages.put(key, page);
        mainPanel.add(page, key);
    }

    // Helper membuat tombol menu
    private void createMenuButton(JPanel panel, String label, String key) {
        JButton btn = new JButton(label);
        btn.addActionListener(e -> {
            // POLYMORPHISM in Action:
            // Kita tidak perlu tahu ini MasterPanel atau HistoryPanel.
            // Kita cukup panggil .refreshData(), dan Java akan menjalankan method yang sesuai dengan objek aslinya.
            BasePage selectedPage = pages.get(key);
            if (selectedPage != null) {
                selectedPage.refreshData(); // Method Overriding dipanggil disini
            }
            cardLayout.show(mainPanel, key);
        });
        panel.add(btn);
    }

    // Tambahkan ini di dalam class MainFrame, sebelum kurung tutup terakhir '}'
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}

