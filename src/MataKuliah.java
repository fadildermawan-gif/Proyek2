/** Data satu mata kuliah (satu baris matakuliah.csv). Tidak dapat diubah (immutable). */
public final class MataKuliah {
    public final String kode;
    public final String nama;
    public final int sks;
    public final int semester;
    public final Tawaran tawaran;

    public MataKuliah(String kode, String nama, int sks, int semester, Tawaran tawaran) {
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.semester = semester;
        this.tawaran = tawaran;
    }
}
