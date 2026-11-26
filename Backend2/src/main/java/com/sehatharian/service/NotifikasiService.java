package com.sehatharian.service;

import com.sehatharian.model.SessionAccess;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Layanan Manajemen Notifikasi Pengguna SehatHarian.
 * Mendukung pengingat tidur & bangun (10 menit sebelum), pengingat hidrasi air,
 * pengingat olahraga (sore 16:00), pengingat absen (pagi 08:00), dan evaluasi mingguan.
 */
public class NotifikasiService {
    private final SessionAccess access;

    public record NotifikasiItem(
        String id,
        String jenis,       // "tidur", "bangun", "minum", "olahraga", "absen", "evaluasi", "motivasi"
        String judul,
        String pesan,
        String waktuTeks,
        boolean dibaca
    ) {}

    private static final Map<Integer, List<NotifikasiItem>> NOTIFIKASI_USER = new ConcurrentHashMap<>();

    public NotifikasiService(SessionAccess access) {
        this.access = java.util.Objects.requireNonNull(access);
    }

    public List<NotifikasiItem> getDaftarNotifikasi(int penggunaId) {
        access.owner(penggunaId);
        return NOTIFIKASI_USER.computeIfAbsent(penggunaId, k -> {
            List<NotifikasiItem> defaultList = new ArrayList<>();
            defaultList.add(new NotifikasiItem(
                "n-1", "absen", "Pengingat Absen Pagi",
                "Jangan lupa catat presensi harianmu hari ini untuk menjaga rekor sehat!",
                "Hari ini, 08:00", false
            ));
            defaultList.add(new NotifikasiItem(
                "n-2", "minum", "Waktunya Minum Air",
                "Minum 1 gelas air putih sekarang untuk menjaga konsentrasi dan stamina tubuh.",
                "Hari ini, 10:00", false
            ));
            defaultList.add(new NotifikasiItem(
                "n-3", "olahraga", "Tantangan Gerak Sehat",
                "Luangkan 15 menit sore ini untuk workout ringan di rumah atau jalan santai.",
                "Hari ini, 16:00", true
            ));
            defaultList.add(new NotifikasiItem(
                "n-4", "tidur", "Persiapan Tidur",
                "10 menit lagi waktu tidur idealmu (22:00). Redupkan lampu dan rilekskan pikiran.",
                "Kemarin, 21:50", true
            ));
            return defaultList;
        });
    }

    public int getJumlahBelumDibaca(int penggunaId) {
        return (int) getDaftarNotifikasi(penggunaId).stream().filter(n -> !n.dibaca()).count();
    }

    public void tandaiSemuaDibaca(int penggunaId) {
        access.owner(penggunaId);
        List<NotifikasiItem> list = NOTIFIKASI_USER.get(penggunaId);
        if (list != null) {
            List<NotifikasiItem> updated = list.stream()
                .map(n -> new NotifikasiItem(n.id(), n.jenis(), n.judul(), n.pesan(), n.waktuTeks(), true))
                .toList();
            NOTIFIKASI_USER.put(penggunaId, new ArrayList<>(updated));
        }
    }

    public void tambahNotifikasi(int penggunaId, String jenis, String judul, String pesan) {
        access.owner(penggunaId);
        List<NotifikasiItem> list = NOTIFIKASI_USER.computeIfAbsent(penggunaId, k -> new ArrayList<>());
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String id = "notif-" + System.currentTimeMillis();
        list.add(0, new NotifikasiItem(id, jenis, judul, pesan, timeStr, false));
    }
}
