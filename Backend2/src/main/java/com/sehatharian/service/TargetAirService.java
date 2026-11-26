package com.sehatharian.service;

import com.sehatharian.model.SessionAccess;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Layanan Pengaturan Target Air dan Hidrasi Harian.
 * Sesuai spesifikasi alur SehatHarian:
 * - Target input satuan ml (500 sampai 5.000 ml).
 * - Tombol "+" dan "-" mengubah angka per 100 ml.
 * - Setelah ditekan "Simpan", target terkunci.
 * - Pilihan ukuran per gelas/botol: 150, 200, 250, 330, 500, dan 600 ml.
 * - Kebutuhan Harian = target harian / ukuran per gelas/botol (dibulatkan ke atas).
 * - Jadwal minum dibagi rata antara jam bangun dan jam tidur dengan status "Sudah minum".
 * - Catatan otomatis evaluasi hidrasi harian.
 */
public class TargetAirService {
    private final SessionAccess access;

    public record JadwalMinumItem(
        int id,
        LocalTime waktu,
        String formatWaktu,
        int takaranMl,
        boolean sudahMinum
    ) {}

    public static class ProfilTargetAir {
        public int targetMl = 1200;
        public boolean locked = false;
        public int ukuranGelasMl = 200;
        public List<JadwalMinumItem> jadwalItems = new ArrayList<>();
        public int totalMinumHariIni = 0;
    }

    private static final Map<Integer, ProfilTargetAir> DATA_TARGET_AIR = new ConcurrentHashMap<>();

    public TargetAirService(SessionAccess access) {
        this.access = java.util.Objects.requireNonNull(access);
    }

    public ProfilTargetAir getProfilTarget(int penggunaId) {
        access.owner(penggunaId);
        return DATA_TARGET_AIR.computeIfAbsent(penggunaId, k -> {
            ProfilTargetAir p = new ProfilTargetAir();
            generateJadwal(p, LocalTime.of(6, 0), LocalTime.of(22, 0));
            return p;
        });
    }

    public void simpanDanKunciTarget(int penggunaId, int targetMl, int ukuranGelasMl, LocalTime jamBangun, LocalTime jamTidur) {
        access.owner(penggunaId);
        ProfilTargetAir p = getProfilTarget(penggunaId);
        if (targetMl < 500) targetMl = 500;
        if (targetMl > 5000) targetMl = 5000;
        p.targetMl = targetMl;
        p.ukuranGelasMl = ukuranGelasMl;
        p.locked = true;
        generateJadwal(p, jamBangun, jamTidur);
    }

    public void generateJadwal(ProfilTargetAir p, LocalTime jamBangun, LocalTime jamTidur) {
        p.jadwalItems.clear();
        int kebutuhanKali = (int) Math.ceil((double) p.targetMl / p.ukuranGelasMl);
        if (kebutuhanKali <= 0) kebutuhanKali = 1;

        if (jamBangun == null) jamBangun = LocalTime.of(6, 0);
        if (jamTidur == null) jamTidur = LocalTime.of(22, 0);

        int menitBangun = jamBangun.getHour() * 60 + jamBangun.getMinute();
        int menitTidur = jamTidur.getHour() * 60 + jamTidur.getMinute();
        if (menitTidur <= menitBangun) menitTidur += 24 * 60;

        int interval = (menitTidur - menitBangun) / Math.max(1, kebutuhanKali);

        for (int i = 0; i < kebutuhanKali; i++) {
            int slotMenit = (menitBangun + i * interval) % (24 * 60);
            LocalTime waktu = LocalTime.of(slotMenit / 60, slotMenit % 60);
            String format = String.format("%02d:%02d", waktu.getHour(), waktu.getMinute());
            p.jadwalItems.add(new JadwalMinumItem(i + 1, waktu, format, p.ukuranGelasMl, false));
        }
    }

    public boolean catatMinumSlot(int penggunaId, int slotId) {
        access.owner(penggunaId);
        ProfilTargetAir p = getProfilTarget(penggunaId);
        for (int i = 0; i < p.jadwalItems.size(); i++) {
            JadwalMinumItem item = p.jadwalItems.get(i);
            if (item.id() == slotId && !item.sudahMinum()) {
                p.jadwalItems.set(i, new JadwalMinumItem(item.id(), item.waktu(), item.formatWaktu(), item.takaranMl(), true));
                p.totalMinumHariIni += item.takaranMl();
                return true;
            }
        }
        return false;
    }

    public void tambahMinumLangsung(int penggunaId, int jumlahMl) {
        access.owner(penggunaId);
        ProfilTargetAir p = getProfilTarget(penggunaId);
        p.totalMinumHariIni += jumlahMl;
    }

    public String hitungCatatanHidrasi(int totalMl, int targetMl) {
        if (targetMl <= 0) targetMl = 2000;
        double persen = (totalMl / (double) targetMl) * 100.0;
        if (persen < 50.0) {
            return "Asupan airmu baru " + (int) persen + "% dari target harian. Segera minum untuk mencegah dehidrasi, rasa lelah, dan penurunan konsentrasi!";
        } else if (persen < 100.0) {
            return "Bagus! Kamu sudah mencapai " + (int) persen + "% dari target harian. Sedikit lagi menuju hidrasi ideal hari ini!";
        } else {
            return "Hebat! Target hidrasi harian tercapai (" + (int) persen + "%). Tubuhmu mendapatkan asupan cairan optimal untuk metabolisme tubuh.";
        }
    }
}
