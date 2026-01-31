package PBO;

import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PerpustakaanGUI extends JFrame {
    private List<Dokumen> database = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtId, txtJudul, txtPenulis;
    private final String FILE_NAME = "database_perpustakaan.txt";

    public PerpustakaanGUI() {
        setTitle("Sistem Perpustakaan UTB - Versi.1.0");
        setSize(850, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15)); // Margin antar komponen [cite: 61, 63]

        muatDataDariFile(); // File Handling [cite: 51]

        // --- PANEL ATAS: INPUT & TOMBOL TAMBAH (Dijejerkan) ---
        JPanel panelUtara = new JPanel(new BorderLayout(10, 10));
        panelUtara.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // Sub-panel untuk Input Fields
        JPanel panelFields = new JPanel(new GridLayout(3, 2, 10, 10));
        panelFields.add(new JLabel("ID Buku:"));
        txtId = new JTextField();
        panelFields.add(txtId);

        panelFields.add(new JLabel("Judul:"));
        txtJudul = new JTextField();
        panelFields.add(txtJudul);

        panelFields.add(new JLabel("Penulis:"));
        txtPenulis = new JTextField();
        panelFields.add(txtPenulis);

        // Sub-panel untuk Tombol Tambah (Di sisi kanan inputan)
        JPanel panelTombolTambah = new JPanel(new BorderLayout());
        JButton btnTambah = new JButton("<html><center>TAMBAH<br>BUKU</center></html>");
        btnTambah.setPreferredSize(new Dimension(120, 0)); // Lebar tombol tetap
        btnTambah.setBackground(new Color(46, 204, 113)); // Warna hijau [cite: 50]
        btnTambah.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelTombolTambah.add(btnTambah, BorderLayout.CENTER);

        panelUtara.add(panelFields, BorderLayout.CENTER);
        panelUtara.add(panelTombolTambah, BorderLayout.EAST);
        add(panelUtara, BorderLayout.NORTH);

        // --- PANEL TENGAH: TABEL ---
        String[] kolom = {"ID", "Judul", "Penulis", "Status",};
        tableModel = new DefaultTableModel(kolom, 0);
        table = new JTable(tableModel);
        table.setRowHeight(25); // Baris lebih tinggi agar mudah dibaca
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        // --- PANEL BAWAH: AKSI ---
        JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton btnPinjam = new JButton("Pinjam Buku");
        JButton btnKembali = new JButton("Kembalikan");
        JButton btnHapus = new JButton("Hapus Data");
        
        // Styling tombol bawah
        Dimension btnSize = new Dimension(150, 40);
        btnPinjam.setPreferredSize(btnSize);
        btnKembali.setPreferredSize(btnSize);
        btnHapus.setPreferredSize(btnSize);

        panelAksi.add(btnPinjam);
        panelAksi.add(btnKembali);
        panelAksi.add(btnHapus);
        add(panelAksi, BorderLayout.SOUTH);

        // --- LOGIKA EVENT ---
        btnTambah.addActionListener(e -> {
            tambahData();
            simpanKeFile();
        });

        btnPinjam.addActionListener(e -> {
            ubahStatus(StatusPinjam.DIPINJAM);
            simpanKeFile();
        });

        btnKembali.addActionListener(e -> {
            ubahStatus(StatusPinjam.TERSEDIA);
            simpanKeFile();
        });

        btnHapus.addActionListener(e -> {
            hapusData();
            simpanKeFile();
        });

        refreshTable();
        setVisible(true);
    }

    // Methods (muatDataDariFile, simpanKeFile, tambahData, dll.) tetap sama seperti sebelumnya
    private void muatDataDariFile() {
    File file = new File(FILE_NAME);
    if (!file.exists()) return;

    try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
        String baris;
        database.clear(); // Bersihkan list lama
        while ((baris = br.readLine()) != null) {
            String[] d = baris.split(",");
            if (d.length >= 7) { // Sesuai jumlah kolom di Buku.java
                Buku b = new Buku(d[1], d[2], d[3]);
                b.setStatus(StatusPinjam.valueOf(d[4]));
                b.setPeminjam(d[5]);
                b.setTanggalPinjam(d[6]);
                database.add(b);
            }
        }
    } catch (Exception e) {
        System.out.println("Error saat muat file: " + e.getMessage());
    }
}

    private void simpanKeFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Dokumen d : database) pw.println(d.keFormatFile());
        } catch (IOException e) { JOptionPane.showMessageDialog(this, "Gagal simpan."); }
    }

    private void tambahData() {
        if (!txtId.getText().isEmpty() && !txtJudul.getText().isEmpty()) {
            database.add(new Buku(txtId.getText(), txtJudul.getText(), txtPenulis.getText()));
            refreshTable();
            txtId.setText(""); txtJudul.setText(""); txtPenulis.setText("");
        }
    }

   private void ubahStatus(StatusPinjam status) {
    int row = table.getSelectedRow();
    if (row != -1) {
        Buku b = (Buku) database.get(row);
        
        // --- VALIDASI AWAL ---
        if (status == StatusPinjam.DIPINJAM) {
            // Cek apakah buku sudah dipinjam orang lain
            if (b.getStatus() == StatusPinjam.DIPINJAM) {
                JOptionPane.showMessageDialog(this, 
                    "Maaf, buku '" + b.getJudul() + "' sedang dipinjam oleh " + b.getPeminjam() + "!", 
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
                return; // Berhenti di sini, jangan lanjut ke proses input nama
            }

            // Jika TERSEDIA, baru minta input nama peminjam
            String nama = JOptionPane.showInputDialog(this, "Masukkan Nama Peminjam:");
            if (nama != null && !nama.trim().isEmpty()) {
                b.setPeminjam(nama);
                b.setStatus(StatusPinjam.DIPINJAM);
                b.setTanggalPinjam(java.time.LocalDate.now().toString()); 
                
                new Transaksi(b, nama).catatLog("MEMINJAM");
                JOptionPane.showMessageDialog(this, "Berhasil dipinjam oleh " + nama);
            }
        } else {
            // Logika Pengembalian (Kembalikan status ke TERSEDIA)
            if (b.getStatus() == StatusPinjam.TERSEDIA) {
                JOptionPane.showMessageDialog(this, "Buku ini sudah tersedia di rak!");
                return;
            }

            // Simulasi Denda & Reset Data
            java.time.LocalDate pinjamPalsu = java.time.LocalDate.now().minusDays(10);
            java.time.LocalDate tglPinjamAsli = java.time.LocalDate.parse(b.getTanggalPinjam());
            long denda = Transaksi.hitungDendaJikaAda(tglPinjamAsli, java.time.LocalDate.now());
            
            String pesan = "Buku telah dikembalikan.";
            if (denda > 0) pesan += "\nTerlambat! Denda: Rp " + denda;
            
            JOptionPane.showMessageDialog(this, pesan);
            
            b.setPeminjam("-");
            b.setTanggalPinjam("-");
            b.setStatus(StatusPinjam.TERSEDIA);
            new Transaksi(b, "Sistem").catatLog("MENGEMBALIKAN");
        }
        
        refreshTable();
        simpanKeFile(); // File Handling: Update status di database_perpustakaan.txt
    } else {
        JOptionPane.showMessageDialog(this, "Pilih buku di tabel terlebih dahulu!");
    }
}

    private void hapusData() {
        int row = table.getSelectedRow();
        if (row != -1) {
            database.remove(row);
            refreshTable();
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Dokumen d : database) {
            if (d instanceof Buku) {
            Buku b = (Buku) d;
            tableModel.addRow(new Object[]{
                b.getId(), 
                b.getJudul(), 
                "Buku", 
                b.getStatus(), 
                b.getPeminjam() // Ambil nama peminjam di sini
            });
        }
    }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PerpustakaanGUI());
    }
}