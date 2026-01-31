package PBO;

public abstract class Dokumen implements OperasiData{
    //Atribut private agar data terlindungi
    private String id; 
    private String judul;
    private StatusPinjam status; // Menggunakan Enum

    // Constructor berparameter
    public Dokumen(String id, String judul) {
        this.id = id;
        this.judul = judul;
        this.status = StatusPinjam.TERSEDIA;
    }

    // mengakses atribut private (Enkapsulasi)
    public String getId() { return id; }
    public String getJudul() { return judul; }
    public StatusPinjam getStatus() { return status; }
    public void setStatus(StatusPinjam status) { this.status = status; }

    // implementasikan oleh subclass
    public abstract void infoKategori();
}
