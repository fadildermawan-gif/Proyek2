import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Sistem rekomendasi pengambilan mata kuliah.
 *
 * Pemakaian:
 *   java Main matakuliah.csv prasyarat.csv mhs_xx.txt
 */
public class Main {

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Pemakaian: java Main <matakuliah.csv> <prasyarat.csv> <mhs_xx.txt>");
            System.exit(1);
        }
        try {
            GrafMataKuliah graf = new GrafMataKuliah();
            muatMataKuliah(args[0], graf);
            muatPrasyarat(args[1], graf);

            boolean[] lulus = new boolean[graf.jumlah()];
            Tawaran semester = muatMahasiswa(args[2], graf, lulus);

            SistemRekomendasi sistem = new SistemRekomendasi(graf);
            SistemRekomendasi.Hasil hasil = sistem.rekomendasikan(lulus, semester);
            cetak(graf, hasil);
        } catch (IOException e) {
            System.err.println("Gagal membaca berkas: " + e.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Kesalahan data: " + e.getMessage());
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------ output

    private static void cetak(GrafMataKuliah graf, SistemRekomendasi.Hasil hasil) {
        System.out.println("Daftar MK yang bisa diambil:");
        if (hasil.bisaDiambil.kosong()) {
            System.out.println("(tidak ada)");
        }
        int no = 1;
        for (DaftarBerantai.Simpul s = hasil.bisaDiambil.kepala(); s != null; s = s.berikut) {
            MataKuliah mk = graf.mataKuliah(s.nilai);
            System.out.println(no + ". " + mk.kode + " " + mk.nama + " " + mk.sks + " SKS");
            no++;
        }

        System.out.println("Daftar MK yang belum bisa diambil semester depan:");
        if (hasil.belumBisa.kosong()) {
            System.out.println("(tidak ada)");
        }
        for (DaftarBerantai.Simpul s = hasil.belumBisa.kepala(); s != null; s = s.berikut) {
            StringBuilder sb = new StringBuilder();
            sb.append(graf.mataKuliah(s.nilai).kode).append(": belum lulus ");
            boolean pertama = true;
            for (DaftarBerantai.Simpul k = hasil.kekurangan[s.nilai].kepala(); k != null; k = k.berikut) {
                if (!pertama) sb.append(", ");
                sb.append(graf.mataKuliah(k.nilai).kode);
                pertama = false;
            }
            System.out.println(sb);
        }
    }

    // ------------------------------------------------------------------- input

    private static BufferedReader buka(String path) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8));
    }

    /** Membuang BOM UTF-8 (jika ada) dan spasi di tepi baris. */
    private static String bersihkan(String baris, boolean barisPertama) {
        if (barisPertama && baris.length() > 0 && baris.charAt(0) == '\uFEFF') {
            baris = baris.substring(1);
        }
        return baris.trim();
    }

    private static String kapital(String s) {
        return s.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private static boolean angka(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return true;
    }

    /** matakuliah.csv: Kode;Nama;sks;semester;ganjil/genap */
    private static void muatMataKuliah(String path, GrafMataKuliah graf) throws IOException {
        try (BufferedReader br = buka(path)) {
            String baris;
            int noBaris = 0;
            while ((baris = br.readLine()) != null) {
                noBaris++;
                baris = bersihkan(baris, noBaris == 1);
                if (baris.isEmpty()) continue;
                String[] kol = baris.split(";", -1);
                if (kol.length < 5) {
                    peringatan(path, noBaris, "kolom kurang dari 5, dilewati");
                    continue;
                }
                String sks = kol[2].trim();
                String sem = kol[3].trim();
                if (noBaris == 1 && !angka(sks)) continue; // baris judul kolom
                Tawaran tawaran = Tawaran.dari(kol[4]);
                if (!angka(sks) || !angka(sem) || tawaran == null || kol[0].trim().isEmpty()) {
                    peringatan(path, noBaris, "format tidak valid, dilewati");
                    continue;
                }
                MataKuliah mk = new MataKuliah(kapital(kol[0]), kol[1].trim(),
                        Integer.parseInt(sks), Integer.parseInt(sem), tawaran);
                if (!graf.tambahMataKuliah(mk)) {
                    peringatan(path, noBaris, "kode " + mk.kode + " duplikat, dilewati");
                }
            }
        }
        if (graf.jumlah() == 0) {
            throw new IllegalArgumentException("matakuliah.csv tidak berisi mata kuliah");
        }
    }

    /** prasyarat.csv: prasyarat;matakuliah (kolom 1 = MK prasyarat, kolom 2 = MK yang memerlukannya) */
    private static void muatPrasyarat(String path, GrafMataKuliah graf) throws IOException {
        try (BufferedReader br = buka(path)) {
            String baris;
            int noBaris = 0;
            while ((baris = br.readLine()) != null) {
                noBaris++;
                baris = bersihkan(baris, noBaris == 1);
                if (baris.isEmpty()) continue;
                String[] kol = baris.split(";", -1);
                if (kol.length < 2) {
                    peringatan(path, noBaris, "kolom kurang dari 2, dilewati");
                    continue;
                }
                String prasyarat = kapital(kol[0]);
                String mk = kapital(kol[1]);
                if (noBaris == 1 && graf.indeksDari(prasyarat) < 0 && graf.indeksDari(mk) < 0) continue; // judul
                if (graf.indeksDari(prasyarat) < 0 || graf.indeksDari(mk) < 0) {
                    peringatan(path, noBaris, "kode MK tidak dikenal (" + prasyarat + ";" + mk + "), dilewati");
                    continue;
                }
                graf.tambahPrasyarat(prasyarat, mk);
            }
        }
    }

    /**
     * mhs_xx.txt:
     *   semester_berikutnya=ganjil|genap
     *   lulus=KODE1,KODE2,...
     * Mengisi array lulus dan mengembalikan semester berikutnya.
     */
    private static Tawaran muatMahasiswa(String path, GrafMataKuliah graf, boolean[] lulus) throws IOException {
        Tawaran semester = null;
        try (BufferedReader br = buka(path)) {
            String baris;
            int noBaris = 0;
            while ((baris = br.readLine()) != null) {
                noBaris++;
                baris = bersihkan(baris, noBaris == 1);
                if (baris.isEmpty()) continue;
                int sama = baris.indexOf('=');
                if (sama < 0) {
                    peringatan(path, noBaris, "tidak ada tanda '=', dilewati");
                    continue;
                }
                String kunci = baris.substring(0, sama).trim().toLowerCase(java.util.Locale.ROOT);
                String nilai = baris.substring(sama + 1).trim();
                if (kunci.equals("semester_berikutnya")) {
                    semester = Tawaran.dari(nilai);
                    if (semester == null || semester == Tawaran.KEDUANYA) {
                        throw new IllegalArgumentException(
                                "semester_berikutnya harus 'ganjil' atau 'genap', bukan '" + nilai + "'");
                    }
                } else if (kunci.equals("lulus")) {
                    String[] kode = nilai.split(",");
                    for (int i = 0; i < kode.length; i++) {
                        String k = kapital(kode[i]);
                        if (k.isEmpty()) continue;
                        int idx = graf.indeksDari(k);
                        if (idx < 0) {
                            peringatan(path, noBaris, "kode MK lulus tidak dikenal: " + k + " (diabaikan)");
                        } else {
                            lulus[idx] = true;
                        }
                    }
                } else {
                    peringatan(path, noBaris, "kunci '" + kunci + "' tidak dikenal, dilewati");
                }
            }
        }
        if (semester == null) {
            throw new IllegalArgumentException("baris semester_berikutnya tidak ditemukan di " + path);
        }
        return semester;
    }

    private static void peringatan(String path, int noBaris, String pesan) {
        System.err.println("Peringatan [" + path + ":" + noBaris + "] " + pesan);
    }
}
