package PBO;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

// Menghubungkan class Dokumen dengan Peminjam 
public class Transaksi {
    private Dokumen dokumen; // Objek Dokumen ada di dalam class Transaksi
    private String peminjam;

    public Transaksi(Dokumen d, String p) {
        this.dokumen = d;
        this.peminjam = p;
    }

    // Method tambahan selain constructor
    public void prosesPinjam() {
        if (dokumen.getStatus() == StatusPinjam.TERSEDIA) {
            dokumen.setStatus(StatusPinjam.DIPINJAM); // Mengubah status (Ubah Data) 
            catatLog("MEMINJAM");
            System.out.println("Peminjaman Berhasil!");
        } else {
            System.out.println("Buku tidak tersedia.");
        }
    }

    public void prosesKembali() {
        dokumen.setStatus(StatusPinjam.TERSEDIA);
        System.out.println("Buku telah dikembalikan.");
    }

    // KONSEP: File Handling - Menyimpan histori transaksi ke file eksternal 
    public void catatLog(String aksi) { 
        try (PrintWriter out = new PrintWriter(new FileWriter("log_transaksi.txt", true))) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
            out.println(dtf.format(LocalDateTime.now()) + " - " + peminjam + " " + aksi + " " + dokumen.getJudul());
        } catch (IOException e) {
            System.out.println("Gagal mencatat log file.");
        }
    }

    public static long hitungDendaJikaAda(LocalDate tglPinjam, LocalDate tglKembali) {
        // Menghitung selisih hari
        long selisihHari = ChronoUnit.DAYS.between(tglPinjam, tglKembali);
        
        // Aturan: Jika lebih dari 7 hari, denda 2000 per hari keterlambatan
        if (selisihHari > 7) {
            return (selisihHari - 7) * 2000;
        }
        return 0;
    }
}
