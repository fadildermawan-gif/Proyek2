/**
 * Semester penawaran sebuah mata kuliah (atau semester berikutnya milik mahasiswa).
 * KEDUANYA dipakai untuk MK yang ditawarkan di semester ganjil maupun genap (Skripsi).
 */
public enum Tawaran {
    GANJIL, GENAP, KEDUANYA;

    /** Mengubah teks ("Ganjil", "genap", "Keduanya") menjadi enum; null jika tidak dikenal. */
    public static Tawaran dari(String teks) {
        if (teks == null) return null;
        String t = teks.trim().toLowerCase(java.util.Locale.ROOT);
        if (t.equals("ganjil")) return GANJIL;
        if (t.equals("genap")) return GENAP;
        if (t.equals("keduanya")) return KEDUANYA;
        return null;
    }

    /** True jika MK dengan tawaran ini dibuka pada semester yang diminta. */
    public boolean dibukaPada(Tawaran semester) {
        return this == KEDUANYA || this == semester;
    }
}
