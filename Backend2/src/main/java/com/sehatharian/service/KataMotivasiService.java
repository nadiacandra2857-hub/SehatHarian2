package com.sehatharian.service;

import java.time.LocalDate;
import java.util.List;

/**
 * Penyedia kumpulan kutipan motivasi harian yang berganti setiap hari.
 * Ditampilkan tepat di bawah nama pengguna pada kartu profil Dashboard.
 */
public class KataMotivasiService {
    private static final List<String> DAFTAR_MOTIVASI = List.of(
        "Satu langkah kecil hari ini lebih baik daripada menunggu waktu yang sempurna.",
        "Kesehatan adalah investasi terbaik untuk kebahagiaan masa depanmu.",
        "Konsistensi harian jauh lebih berdampak daripada intensitas sesaat.",
        "Tubuh bugar berawal dari rutinitas tidur cukup dan hidrasi yang teratur.",
        "Luangkan waktu untuk tubuhmu hari ini, atau tubuhmu yang akan memintanya esok hari.",
        "Setiap gelas air dan setiap gerakan kecil adalah bukti kepedulian pada dirimu.",
        "Mulai langkah sehatmu sekarang. Satu kebiasaan baik sudah cukup untuk memulai!",
        "Kebugaran bukan tentang menjadi yang terbaik, tapi menjadi lebih baik dari kemarin.",
        "Jadikan waktu luangmu bermakna dengan kebiasaan sehat yang menyenangkan.",
        "Istirahat berkualitas malam ini adalah energi produktifmu esok hari."
    );

    public String getMotivasiHariIni(LocalDate tanggal) {
        if (tanggal == null) tanggal = LocalDate.now();
        int index = Math.abs(tanggal.hashCode()) % DAFTAR_MOTIVASI.size();
        return DAFTAR_MOTIVASI.get(index);
    }
}
