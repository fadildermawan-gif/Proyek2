/**
 * Inti program: menentukan MK yang bisa / belum bisa diambil di semester berikutnya.
 *
 * Sebuah MK (yang belum lulus) BISA diambil jika:
 *   1. ditawarkan pada semester berikutnya (Ganjil/Genap; "Keduanya" selalu ditawarkan), dan
 *   2. semua prasyarat langsungnya sudah lulus.
 * Aturan khusus: Skripsi hanya bisa diambil jika semua MK wajib lain sudah lulus.
 *
 * Untuk MK yang ditawarkan tetapi belum memenuhi syarat, dihitung alasan berupa
 * semua MK dalam rantai prasyarat yang belum lulus (DFS post-order, sehingga urutannya
 * dari yang paling mendasar ke yang paling dekat dengan MK tujuan).
 */
public class SistemRekomendasi {

    /** Kode MK yang memiliki persyaratan khusus. */
    public static final String KODE_SKRIPSI = "SKR";

    /** Hasil rekomendasi; semua isi berupa indeks simpul graf. */
    public static class Hasil {
        /** MK yang bisa diambil (urut sesuai matakuliah.csv). */
        public final DaftarBerantai bisaDiambil = new DaftarBerantai();
        /** MK ditawarkan tetapi belum bisa diambil (urut sesuai matakuliah.csv). */
        public final DaftarBerantai belumBisa = new DaftarBerantai();
        /** kekurangan[v] = MK yang belum lulus yang menghalangi v (hanya terisi untuk belumBisa). */
        public final DaftarBerantai[] kekurangan;

        Hasil(int jumlahMk) {
            kekurangan = new DaftarBerantai[jumlahMk];
        }
    }

    private final GrafMataKuliah graf;

    public SistemRekomendasi(GrafMataKuliah graf) {
        this.graf = graf;
    }

    /**
     * @param lulus     lulus[i] == true jika mahasiswa sudah lulus MK berindeks i
     * @param semester  semester berikutnya (GANJIL atau GENAP)
     */
    public Hasil rekomendasikan(boolean[] lulus, Tawaran semester) {
        int n = graf.jumlah();
        Hasil hasil = new Hasil(n);
        int indeksSkripsi = graf.indeksDari(KODE_SKRIPSI);

        for (int v = 0; v < n; v++) {
            if (lulus[v]) continue;                                   // sudah lulus
            if (!graf.mataKuliah(v).tawaran.dibukaPada(semester)) continue; // tidak ditawarkan

            DaftarBerantai kurang = new DaftarBerantai();
            if (v == indeksSkripsi) {
                // Persyaratan khusus: semua MK wajib lain harus sudah lulus.
                for (int u = 0; u < n; u++) {
                    if (u != v && !lulus[u]) kurang.tambah(u);
                }
            } else {
                // Prasyarat langsung belum lulus semua? -> telusuri rantai prasyaratnya.
                if (!semuaPrasyaratLulus(v, lulus)) {
                    kumpulkanKekurangan(v, lulus, new boolean[n], kurang);
                }
            }

            if (kurang.kosong()) {
                hasil.bisaDiambil.tambah(v);
            } else {
                hasil.belumBisa.tambah(v);
                hasil.kekurangan[v] = kurang;
            }
        }
        return hasil;
    }

    private boolean semuaPrasyaratLulus(int v, boolean[] lulus) {
        for (DaftarBerantai.Simpul s = graf.prasyaratDari(v).kepala(); s != null; s = s.berikut) {
            if (!lulus[s.nilai]) return false;
        }
        return true;
    }

    /**
     * DFS pada sisi prasyarat. Simpul yang sudah lulus tidak ditelusuri lebih dalam
     * (rantai di bawahnya dianggap sudah terpenuhi). Penambahan ke hasil dilakukan
     * setelah anak-anaknya selesai (post-order) => urutan topologis.
     * Array dikunjungi mencegah pengulangan pada prasyarat bersama dan loop tak berhingga.
     */
    private void kumpulkanKekurangan(int v, boolean[] lulus, boolean[] dikunjungi,
                                     DaftarBerantai hasil) {
        for (DaftarBerantai.Simpul s = graf.prasyaratDari(v).kepala(); s != null; s = s.berikut) {
            int p = s.nilai;
            if (lulus[p] || dikunjungi[p]) continue;
            dikunjungi[p] = true;
            kumpulkanKekurangan(p, lulus, dikunjungi, hasil);
            hasil.tambah(p);
        }
    }
}
