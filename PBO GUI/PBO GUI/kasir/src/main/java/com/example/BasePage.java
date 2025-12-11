package com.example;

import javax.swing.*;
import java.awt.*;

// ABSTRACT CLASS: Tidak bisa diinstansiasi langsung, tapi jadi kerangka dasar
public abstract class BasePage extends JPanel implements PagePanel {

    protected String pageTitle; // Protected agar bisa diakses subclass

    // OVERLOADING 1: Constructor dengan parameter judul
    public BasePage(String title) {
        this.pageTitle = title;
        initLayout();
    }

    // OVERLOADING 2: Constructor tanpa parameter (Default title)
    public BasePage() {
        this("Untitled Page"); // Memanggil constructor lain (this)
        initLayout();
    }

    private void initLayout() {
        setLayout(new BorderLayout());
        JLabel lblTitle = new JLabel(pageTitle, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblTitle, BorderLayout.NORTH);
    }

    // Helper method untuk menampilkan pesan (bisa dipakai semua anak)
    protected void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    // OVERRIDE dari Interface PagePanel
    @Override
    public String getTitle() {
        return this.pageTitle;
    }

    // Method abstract: Anak WAJIB mengimplementasikan isinya
    protected abstract void initComponents(); 
}