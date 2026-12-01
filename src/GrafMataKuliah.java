/**
 * Graf berarah peta mata kuliah, direpresentasikan dengan adjacency list.
 *
 * - Simpul  : setiap mata kuliah (indeks 0..n-1 sesuai urutan di matakuliah.csv).
 * - Sisi    : v -> u berarti "v membutuhkan u sebagai prasyarat langsung".
 *             Daftar sisi keluar tiap simpul disimpan sebagai DaftarBerantai.
 * - Pencarian kode -> indeks memakai TabelHash (O(1) rata-rata).
 *
 * Seluruh penyimpanan memakai array biasa + struktur buatan sendiri (tanpa java.util).
 */
public class GrafMataKuliah {

    private MataKuliah[] mataKuliah = new MataKuliah[16];
    private DaftarBerantai[] prasyarat = new DaftarBerantai[16];
    private int jumlah;
    private final TabelHash indeksKode = new TabelHash();

    /** Menambah simpul. Mengembalikan false jika kode sudah ada. */
    public boolean tambahMataKuliah(MataKuliah mk) {
        if (indeksKode.berisi(mk.kode)) return false;
        if (jumlah == mataKuliah.length) {
            gandakanKapasitas();
        }
        mataKuliah[jumlah] = mk;
        prasyarat[jumlah] = new DaftarBerantai();
        indeksKode.taruh(mk.kode, jumlah);
        jumlah++;
        return true;
    }

    /**
     * Menambah sisi: MK {@code kodeMk} membutuhkan {@code kodePrasyarat}.
     * Mengembalikan false jika salah satu kode tidak dikenal atau sisi sudah ada.
     */
    public boolean tambahPrasyarat(String kodePrasyarat, String kodeMk) {
        int p = indeksKode.ambil(kodePrasyarat);
        int m = indeksKode.ambil(kodeMk);
        if (p < 0 || m < 0 || p == m) return false;
        if (prasyarat[m].berisi(p)) return false;
        prasyarat[m].tambah(p);
        return true;
    }

    /** Indeks simpul untuk sebuah kode MK; -1 jika tidak ada. */
    public int indeksDari(String kode) {
        return indeksKode.ambil(kode);
    }

    public MataKuliah mataKuliah(int indeks) {
        return mataKuliah[indeks];
    }

    /** Daftar indeks prasyarat langsung dari MK tersebut. */
    public DaftarBerantai prasyaratDari(int indeks) {
        return prasyarat[indeks];
    }

    public int jumlah() {
        return jumlah;
    }

    private void gandakanKapasitas() {
        MataKuliah[] mkBaru = new MataKuliah[mataKuliah.length * 2];
        DaftarBerantai[] prBaru = new DaftarBerantai[prasyarat.length * 2];
        for (int i = 0; i < jumlah; i++) {
            mkBaru[i] = mataKuliah[i];
            prBaru[i] = prasyarat[i];
        }
        mataKuliah = mkBaru;
        prasyarat = prBaru;
    }
}
