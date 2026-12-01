/**
 * Hash table (separate chaining) dengan kunci String dan nilai int.
 * Dipakai untuk memetakan kode MK -> indeks simpul graf dalam O(1) rata-rata.
 * Ukuran tabel otomatis dilipatduakan jika faktor beban melebihi 0,75.
 */
public class TabelHash {

    private static class Entri {
        final String kunci;
        int nilai;
        Entri berikut;

        Entri(String kunci, int nilai, Entri berikut) {
            this.kunci = kunci;
            this.nilai = nilai;
            this.berikut = berikut;
        }
    }

    private Entri[] ember;
    private int jumlah;

    public TabelHash() {
        ember = new Entri[16];
    }

    /** Fungsi hash polinomial: h = h*31 + karakter. */
    private static int indeks(String kunci, int panjangTabel) {
        int h = 0;
        for (int i = 0; i < kunci.length(); i++) {
            h = 31 * h + kunci.charAt(i);
        }
        return (h & 0x7fffffff) % panjangTabel;
    }

    /** Menyimpan pasangan kunci-nilai; menimpa jika kunci sudah ada. */
    public void taruh(String kunci, int nilai) {
        int i = indeks(kunci, ember.length);
        for (Entri e = ember[i]; e != null; e = e.berikut) {
            if (e.kunci.equals(kunci)) {
                e.nilai = nilai;
                return;
            }
        }
        ember[i] = new Entri(kunci, nilai, ember[i]);
        jumlah++;
        if (jumlah > ember.length * 3 / 4) {
            perbesar();
        }
    }

    /** Mengambil nilai untuk kunci; -1 jika tidak ada. */
    public int ambil(String kunci) {
        int i = indeks(kunci, ember.length);
        for (Entri e = ember[i]; e != null; e = e.berikut) {
            if (e.kunci.equals(kunci)) return e.nilai;
        }
        return -1;
    }

    public boolean berisi(String kunci) {
        return ambil(kunci) != -1;
    }

    public int ukuran() {
        return jumlah;
    }

    private void perbesar() {
        Entri[] lama = ember;
        ember = new Entri[lama.length * 2];
        for (int b = 0; b < lama.length; b++) {
            Entri e = lama[b];
            while (e != null) {
                Entri selanjutnya = e.berikut;
                int i = indeks(e.kunci, ember.length);
                e.berikut = ember[i];
                ember[i] = e;
                e = selanjutnya;
            }
        }
    }
}
