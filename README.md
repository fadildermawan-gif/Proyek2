# Proyek 2 Algoritma dan Struktur Data - Sistem Rekomendasi Pengambilan Mata Kuliah

## Nama Anggota kelompok : Fadil Dermawan_255150207111007, Muhammad Fatahillah Al Fadli_255150207111008, Muhammad Andika Ramadhan Subandi_255150207111002
Program menampilkan daftar mata kuliah (MK) wajib yang **bisa** diambil di semester berikutnya
beserta daftar MK yang **belum bisa** diambil lengkap dengan alasannya.

Sebuah MK bisa diambil jika (1) ditawarkan pada semester berikutnya (Ganjil/Genap) dan
(2) semua MK prasyaratnya sudah lulus. Persyaratan khusus: **Skripsi** hanya bisa diambil
jika semua MK wajib lain sudah lulus.

## Struktur Data (dibuat sendiri, tanpa `java.util` collections)

| Kelas | Fungsi |
|---|---|
| `GrafMataKuliah` | Graf berarah (adjacency list). Simpul = MK, sisi `v -> u` = "v butuh prasyarat u" |
| `DaftarBerantai` | Singly linked list (head + tail) untuk adjacency list dan penampung hasil |
| `TabelHash` | Hash table separate chaining, memetakan kode MK -> indeks simpul (auto-resize) |
| `SistemRekomendasi` | Algoritma pengecekan prasyarat + DFS post-order untuk alasan |
| `Main` | Membaca berkas dan mencetak hasil |

## Cara Menjalankan

Butuh JDK 8 atau lebih baru.

```bash
mkdir -p out
javac -d out src/*.java
java -cp out Main data/matakuliah.csv data/prasyarat.csv data/mhs_01.txt
```

Format berkas:

- `matakuliah.csv` : `Kode;Nama;sks;semester;ganjil/genap` (Skripsi = `Keduanya`)
- `prasyarat.csv` : `prasyarat;matakuliah` (kolom 1 = MK prasyarat, kolom 2 = MK yang membutuhkannya)
- `mhs_xx.txt` : `semester_berikutnya=ganjil|genap` dan `lulus=KODE1,KODE2,...`

Contoh output ada di folder `contoh_output/`, laporan di `laporan/`.
