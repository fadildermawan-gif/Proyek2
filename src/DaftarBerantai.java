/**
 * Singly linked list berisi bilangan bulat (indeks mata kuliah).
 * Dibuat sendiri (tanpa java.util). Mempunyai pointer ekor sehingga tambah() O(1).
 * Dipakai sebagai adjacency list pada graf dan sebagai penampung hasil.
 */
public class DaftarBerantai {

    /** Simpul list. */
    public static class Simpul {
        public final int nilai;
        public Simpul berikut;

        Simpul(int nilai) {
            this.nilai = nilai;
        }
    }

    private Simpul kepala;
    private Simpul ekor;
    private int ukuran;

    /** Menambah nilai di akhir list. O(1). */
    public void tambah(int nilai) {
        Simpul baru = new Simpul(nilai);
        if (kepala == null) {
            kepala = baru;
        } else {
            ekor.berikut = baru;
        }
        ekor = baru;
        ukuran++;
    }

    /** Mencari nilai secara linear. O(n). */
    public boolean berisi(int nilai) {
        for (Simpul s = kepala; s != null; s = s.berikut) {
            if (s.nilai == nilai) return true;
        }
        return false;
    }

    /** Simpul pertama; telusuri dengan s = s.berikut sampai null. */
    public Simpul kepala() {
        return kepala;
    }

    public int ukuran() {
        return ukuran;
    }

    public boolean kosong() {
        return ukuran == 0;
    }
}
