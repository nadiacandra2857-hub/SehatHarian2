package com.sehatharian.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Layanan data master Workout dan Gerakan Latihan SehatHarian.
 * Mendukung 3 kategori:
 * 1. Didalam Rumah (dalam_rumah)
 * 2. Diluar Rumah (luar_rumah)
 * 3. Khusus Lansia (khusus_lansia)
 */
public class WorkoutMasterService {

    public record GerakanWorkout(
        String id,
        String nama,
        String kategori,        // "dalam_rumah", "luar_rumah", "khusus_lansia"
        String labelKategori,   // "Didalam Rumah", "Diluar Rumah", "Khusus Lansia"
        int durasiDetik,
        String formatDurasi,    // "00:45", "15:00", dll
        String videoPath,       // resource URL/path mp4
        String thumbnailPath,   // resource path image
        String instruksi
    ) {}

    private final List<GerakanWorkout> semuaGerakan = new ArrayList<>();

    public WorkoutMasterService() {
        initData();
    }

    private void initData() {
        // --- 1. DIDALAM RUMAH (8 gerakan, 4x2 grid) ---
        semuaGerakan.add(new GerakanWorkout(
            "dr-1", "Sumo Squat", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Sumo_Squad.mp4",
            "/images/team/Sumo_Squad.jpg",
            "Buka kaki selebar bahu dengan jari kaki mengarah ke luar 45 derajat. Turunkan pinggul hingga paha sejajar lantai, tahan dada tetap tegak."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "dr-2", "Push Up", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Push_Up.mp4",
            "/images/team/Push_Up.jpg",
            "Posisikan tangan sejajar bahu, tubuh membentuk garis lurus dari kepala hingga tumit. Turunkan tubuh hingga siku 90 derajat."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "dr-3", "Sit Up", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Sit_Up.mp4",
            "/images/team/Sit_Up.jpg",
            "Berbaring telentang dengan lutut ditekuk. Angkat tubuh bagian atas menuju lutut dengan mengencangkan otot perut."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "dr-4", "Mountain Climbers", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Mountain_Climbers.mp4",
            "/images/team/Mountain_Climbers.jpg",
            "Mulai dari posisi plank tinggi, dorong lutut secara bergantian menuju dada layaknya sedang mendaki."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "dr-5", "Flutter Kicks", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Flutter_kicks.mp4",
            "/images/team/Flutter_kicks.jpg",
            "Berbaring terlentang, letakkan tangan di samping tubuh. Angkat kedua kaki sedikit dari lantai dan gerakkan naik turun bergantian."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "dr-6", "Bicycle Kick", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Bycycle_Kick.mp4",
            "/images/team/Bycycle_Kick.jpg",
            "Putar siku kanan ke arah lutut kiri yang ditekuk, lakukan bergantian seperti mengayuh sepeda untuk melatih otot obliques."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "dr-7", "Jumping Jacks", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Jumping_Jacks.mp4",
            "/images/team/Push_Up.jpg",
            "Lompat dengan membuka kaki dan merentangkan tangan ke atas kepala secara bersamaan, lalu kembali ke posisi awal."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "dr-8", "Tricep Dip", "dalam_rumah", "Didalam Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/DalamRumah/Tricep_Dip.mp4",
            "/images/team/Tricep_Dip.jpg",
            "Gunakan tepi kursi atau lantai, tekuk siku ke belakang untuk menurunkan tubuh, lalu dorong kembali ke atas."
        ));

        // --- 2. DILUAR RUMAH (6 gerakan) ---
        semuaGerakan.add(new GerakanWorkout(
            "lr-1", "Jalan Kaki", "luar_rumah", "Diluar Rumah", 1800, "30:00",
            "/images/Workout/DatasetAktivitas/LuarRumah/Jalan_Kaki.mp4",
            "/images/team/Jalan_Kaki.jpg",
            "Berjalan dengan ritme santai namun konsisten di area terbuka untuk melancarkan sirkulasi darah dan pernapasan."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "lr-2", "Jogging", "luar_rumah", "Diluar Rumah", 1200, "20:00",
            "/images/Workout/DatasetAktivitas/LuarRumah/Jogging.mp4",
            "/images/team/Jogging.jpg",
            "Lari ringan dengan langkah stabil. Jaga postur tubuh tegak dan pernapasan berirama."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "lr-3", "Lompat Jongkok", "luar_rumah", "Diluar Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/LuarRumah/Lompat_Jongkok.mp4",
            "/images/team/Sumo_Squad.jpg",
            "Turun ke posisi squat, lalu lompat secara eksplosif ke atas. Mendaratlah dengan lembut menggunakan ujung kaki."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "lr-4", "Sit Up V", "luar_rumah", "Diluar Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/LuarRumah/Sit_UpV.mp4",
            "/images/team/Sit_Up.jpg",
            "Angkat batang tubuh dan kaki secara bersamaan membentuk huruf V untuk aktivasi otot inti maksimal."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "lr-5", "Outdoor Push Up", "luar_rumah", "Diluar Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/LuarRumah/Push_Up.mp4",
            "/images/team/Push_Up.jpg",
            "Latihan kekuatan dada dan lengan di area outdoor atau bangku taman dengan tumpuan yang stabil."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "lr-6", "Outdoor Jumping Jacks", "luar_rumah", "Diluar Rumah", 45, "00:45",
            "/images/Workout/DatasetAktivitas/LuarRumah/Jumping_Jacks.mp4",
            "/images/team/Push_Up.jpg",
            "Kardio ritmis di udara segar untuk meningkatkan kapasitas paru-paru dan membakar kalori."
        ));

        // --- 3. KHUSUS LANSIA (6 gerakan ramah sendi) ---
        semuaGerakan.add(new GerakanWorkout(
            "ls-1", "Jalan Santai", "khusus_lansia", "Khusus Lansia", 900, "15:00",
            "/images/Workout/DatasetAktivitas/LuarRumah/Jalan_Kaki.mp4",
            "/images/team/Jalan_Kaki.jpg",
            "Langkah santai berirama di lingkungan yang aman untuk menjaga kelenturan sendi dan kesehatan jantung lansia."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "ls-2", "Peregangan Leher & Bahu", "khusus_lansia", "Khusus Lansia", 600, "10:00",
            "/images/Workout/DatasetAktivitas/DalamRumah/Tricep_Dip.mp4",
            "/images/team/Tricep_Dip.jpg",
            "Miringkan kepala perlahan ke kanan dan kiri, lalu putar bahu ke belakang untuk meredakan kekakuan leher."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "ls-3", "Angkat Lutut Sambil Duduk", "khusus_lansia", "Khusus Lansia", 600, "10:00",
            "/images/Workout/DatasetAktivitas/DalamRumah/Flutter_kicks.mp4",
            "/images/team/Flutter_kicks.jpg",
            "Duduk tegak di kursi kokoh, angkat lutut secara bergantian setinggi paha dengan gerakan terkontrol."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "ls-4", "Berdiri-Duduk dari Kursi", "khusus_lansia", "Khusus Lansia", 600, "10:00",
            "/images/Workout/DatasetAktivitas/DalamRumah/Sumo_Squad.mp4",
            "/images/team/Sumo_Squad.jpg",
            "Berdiri dari posisi duduk tanpa dorongan tangan jika mampu, tahan sejenak lalu duduk kembali dengan perlahan."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "ls-5", "Memutar Pergelangan", "khusus_lansia", "Khusus Lansia", 300, "05:00",
            "/images/Workout/DatasetAktivitas/DalamRumah/Bycycle_Kick.mp4",
            "/images/team/Bycycle_Kick.jpg",
            "Putar pergelangan tangan dan pergelangan kaki searah jarum jam dan berlawanan untuk kelancaran mobilitas."
        ));
        semuaGerakan.add(new GerakanWorkout(
            "ls-6", "Keseimbangan Satu Kaki", "khusus_lansia", "Khusus Lansia", 300, "05:00",
            "/images/Workout/DatasetAktivitas/DalamRumah/Mountain_Climbers.mp4",
            "/images/team/Mountain_Climbers.jpg",
            "Berdiri di dekat dinding atau sandaran kursi, angkat satu kaki selama 10-15 detik untuk melatih keseimbangan tubuh."
        ));
    }

    public List<GerakanWorkout> getSemuaGerakan() {
        return List.copyOf(semuaGerakan);
    }

    public List<GerakanWorkout> getGerakanByKategori(String kategori) {
        if (kategori == null) return getSemuaGerakan();
        String normalized = kategori.toLowerCase().trim();
        return semuaGerakan.stream()
            .filter(g -> g.kategori().equalsIgnoreCase(normalized))
            .toList();
    }

    public String tentukanKategoriRekomendasi(String golonganUsia, String golonganKesibukan) {
        if ("lansia".equalsIgnoreCase(golonganUsia)) {
            return "khusus_lansia";
        }
        if ("luar_rumah".equalsIgnoreCase(golonganKesibukan)) {
            return "luar_rumah";
        }
        return "dalam_rumah";
    }

    public GerakanWorkout cariGerakan(String id) {
        return semuaGerakan.stream()
            .filter(g -> g.id().equals(id))
            .findFirst()
            .orElse(semuaGerakan.get(0));
    }
}
