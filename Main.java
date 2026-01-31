package PBO;

import java.util.*;
import java.io.*;

// KONSEP: Class Main [cite: 21]
public class Main {
    private static List<Dokumen> database = new ArrayList<>();
    private static final String FILE_NAME = "database_perpustakaan.txt"; // Untuk File Handling 
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        muatDataDariFile(); // Membaca data saat aplikasi dibuka 

        while (true) {
            // Menu Program berbasis teks [cite: 52, 53]
            System.out.println("\n--- SISTEM PERPUSTAKAAN UTB ---");
            System.out.println("1. Tambah Data"); // [cite: 54]
            System.out.println("2. Tampilkan Data"); // [cite: 55]
            System.out.println("3. Cari Data"); // [cite: 56]
            System.out.println("4. Ubah Data (Pinjam/Kembali)"); // [cite: 57]
            System.out.println("5. Cek Status Data"); // [cite: 58]
            System.out.println("6. Keluar"); // [cite: 59]
            System.out.print("Pilih menu: ");

            try {
                // KONSEP: Wrapper Class untuk validasi input [cite: 49]
                int pilihan = Integer.parseInt(sc.nextLine());

                switch (pilihan) {
                    case 1 -> tambahData();
                    case 2 -> tampilkanData();
                    case 3 -> cariData();
                    case 4 -> ubahStatusData();
                    case 5 -> cekStatus();
                    case 6 -> {
                        simpanKeFile(); // Simpan sebelum keluar [cite: 51, 61]
                        System.out.println("Menutup program...");
                        System.exit(0);
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: Masukkan angka yang valid!");
            }
        }
    }

    private static void muatDataDariFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                String[] d = baris.split(",");
                Buku b = new Buku(d[1], d[2], d[3]);
                b.setStatus(StatusPinjam.valueOf(d[4]));
                database.add(b);
            }
        } catch (IOException e) {
            // File belum ada, abaikan [cite: 61]
        }
    }

    private static void simpanKeFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Dokumen d : database) {
                pw.println(d.keFormatFile());
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data.");
        }
    }

    private static void tambahData() {
        System.out.print("ID: "); String id = sc.nextLine();
        System.out.print("Judul: "); String jd = sc.nextLine();
        System.out.print("Penulis: "); String pn = sc.nextLine();
        database.add(new Buku(id, jd, pn));
        simpanKeFile();
        System.out.println("Data berhasil ditambahkan.");
    }

    private static void tampilkanData() {
        if (database.isEmpty()) System.out.println("Data kosong.");
        for (Dokumen d : database) d.tampilkanDetail();
    }

    private static void cariData() {
        System.out.print("Cari Judul: ");
        String k = sc.nextLine();
        for (Dokumen d : database) {
            if (d.getJudul().equalsIgnoreCase(k)) {
                d.tampilkanDetail();
                return;
            }
        }
        System.out.println("Data tidak ditemukan.");
    }

    private static void ubahStatusData() {
        System.out.print("Masukkan ID Buku: ");
        String id = sc.nextLine();
        for (Dokumen d : database) {
            if (d.getId().equals(id)) {
                Transaksi t = new Transaksi(d, "Mahasiswa UTB");
                System.out.print("1. Pinjam | 2. Kembalikan: ");
                int opsi = Integer.parseInt(sc.nextLine());
                if (opsi == 1) t.prosesPinjam();
                else t.prosesKembali();
                simpanKeFile();
                return;
            }
        }
    }

    private static void cekStatus() {
        for (Dokumen d : database) {
            System.out.println(d.getJudul() + " -> Status: " + d.getStatus());
        }
    }
}