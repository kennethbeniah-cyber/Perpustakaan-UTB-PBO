package PBO;

public class Buku extends Dokumen {
    private String penulis;
    private String peminjam; // Atribut private tambahan (Enkapsulasi)
    private String tanggalPinjam;

    public Buku(String id, String judul, String penulis) {
        super(id, judul);
        this.penulis = penulis;
        this.peminjam = "-"; // Default kosong
        this.tanggalPinjam = "-";
    }

    public String getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(String tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

    // Getter dan Setter untuk Peminjam
    public String getPeminjam() { return peminjam; }
    public void setPeminjam(String peminjam) { this.peminjam = peminjam; }

    @Override
    public void infoKategori() { System.out.println("Kategori: Buku Fisik"); }

    @Override
    public void tampilkanDetail() {
        System.out.println("[" + getId() + "] " + getJudul() + " | Peminjam: " + peminjam);
    }

    @Override
    public String keFormatFile() {
    // Pastikan urutannya: Jenis, ID, Judul, Penulis, Status, Peminjam, TanggalPinjam
    return "BUKU," + getId() + "," + getJudul() + "," + penulis + "," + getStatus() + "," + peminjam + "," + tanggalPinjam;
}
}
