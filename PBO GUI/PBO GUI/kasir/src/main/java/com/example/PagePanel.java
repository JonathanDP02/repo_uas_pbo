package com.example;

// INTERFACE: Kontrak yang harus dipatuhi oleh kelas yang mengimplementasikannya
public interface PagePanel {
    void refreshData(); // Setiap halaman WAJIB punya cara untuk refresh data
    String getTitle();  // Setiap halaman WAJIB punya judul
}