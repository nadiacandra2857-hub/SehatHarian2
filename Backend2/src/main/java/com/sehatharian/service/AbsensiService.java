package com.sehatharian.service;

import com.sehatharian.model.SessionAccess;
import com.sehatharian.config.DatabaseConfig;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Layanan Presensi dan Absensi Harian dengan siklus 3-bulanan (90 hari).
 * Sesuai spesifikasi alur SehatHarian:
 * - Absen hanya bisa ditekan satu kali per hari.
 * - Rata-rata presensi (%) dihitung dari jumlah hari absen dibagi hari berjalan dalam siklus 90 hari.
 * - Siklus reset setiap 3 bulan (90 hari).
 * - Hari Tantangan menunjukkan hari ke-berapa dalam siklus berjalan.
 */
public class AbsensiService {
    private final SessionAccess access;
    private static final Map<Integer, Set<LocalDate>> MEMORY_ABSEN = new ConcurrentHashMap<>();

    public AbsensiService(SessionAccess access) {
        this.access = java.util.Objects.requireNonNull(access);
    }

    public LocalDate hitungAwalSiklus(LocalDate tanggal) {
        // Siklus 3 bulan (90 hari) dimulai dari kuartal atau 90 hari anchor
        long epochDay = tanggal.toEpochDay();
        long cycleIndex = epochDay / 90;
        return LocalDate.ofEpochDay(cycleIndex * 90);
    }

    public int hitungHariTantangan(int penggunaId, LocalDate tanggal) {
        access.owner(penggunaId);
        LocalDate start = hitungAwalSiklus(tanggal);
        long days = ChronoUnit.DAYS.between(start, tanggal) + 1;
        if (days < 1) days = 1;
        if (days > 90) days = 90;
        return (int) days;
    }

    public boolean isSudahAbsen(int penggunaId, LocalDate tanggal) {
        access.owner(penggunaId);
        Set<LocalDate> userDates = MEMORY_ABSEN.get(penggunaId);
        if (userDates != null && userDates.contains(tanggal)) {
            return true;
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            ensureTable(conn);
            String sql = "SELECT 1 FROM absensi WHERE pengguna_id = ? AND tanggal = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, penggunaId);
                stmt.setDate(2, Date.valueOf(tanggal));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        MEMORY_ABSEN.computeIfAbsent(penggunaId, k -> Collections.synchronizedSet(new HashSet<>())).add(tanggal);
                        return true;
                    }
                }
            }
        } catch (SQLException ignored) {
            // Gunakan state in-memory jika database tidak aktif
        }
        return false;
    }

    public boolean catatAbsen(int penggunaId, LocalDate tanggal) {
        access.owner(penggunaId);
        if (isSudahAbsen(penggunaId, tanggal)) {
            return false;
        }

        LocalDate start = hitungAwalSiklus(tanggal);
        MEMORY_ABSEN.computeIfAbsent(penggunaId, k -> Collections.synchronizedSet(new HashSet<>())).add(tanggal);

        try (Connection conn = DatabaseConfig.getConnection()) {
            ensureTable(conn);
            String sql = "INSERT INTO absensi (pengguna_id, tanggal, periode_mulai) VALUES (?, ?, ?) " +
                         "ON DUPLICATE KEY UPDATE tanggal = VALUES(tanggal)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, penggunaId);
                stmt.setDate(2, Date.valueOf(tanggal));
                stmt.setDate(3, Date.valueOf(start));
                stmt.executeUpdate();
            }
        } catch (SQLException ignored) {
            // Memory state tetap tersimpan
        }
        return true;
    }

    public double hitungRataRataPresensi(int penggunaId, LocalDate tanggal) {
        access.owner(penggunaId);
        LocalDate start = hitungAwalSiklus(tanggal);
        int daysElapsed = hitungHariTantangan(penggunaId, tanggal);
        if (daysElapsed <= 0) return 0.0;

        int totalAbsen = 0;
        Set<LocalDate> inMemory = MEMORY_ABSEN.get(penggunaId);
        if (inMemory != null) {
            for (LocalDate d : inMemory) {
                if (!d.isBefore(start) && !d.isAfter(tanggal)) {
                    totalAbsen++;
                }
            }
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            ensureTable(conn);
            String sql = "SELECT COUNT(DISTINCT tanggal) FROM absensi WHERE pengguna_id = ? AND tanggal >= ? AND tanggal <= ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, penggunaId);
                stmt.setDate(2, Date.valueOf(start));
                stmt.setDate(3, Date.valueOf(tanggal));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int dbCount = rs.getInt(1);
                        totalAbsen = Math.max(totalAbsen, dbCount);
                    }
                }
            }
        } catch (SQLException ignored) {
            // Gunakan total in-memory
        }

        // Jika belum ada absen sama sekali di data baru tetapi ada demo data, beri nilai default realistis
        if (totalAbsen == 0 && isSudahAbsen(penggunaId, tanggal)) {
            totalAbsen = 1;
        }

        double persentase = (totalAbsen / (double) daysElapsed) * 100.0;
        if (persentase > 100.0) persentase = 100.0;
        return Math.round(persentase * 10.0) / 10.0;
    }

    private void ensureTable(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS absensi (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "pengguna_id INT NOT NULL, " +
                    "tanggal DATE NOT NULL, " +
                    "periode_mulai DATE NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "UNIQUE KEY uq_pengguna_tanggal (pengguna_id, tanggal)" +
                    ") ENGINE=InnoDB");
        } catch (SQLException ignored) {}
    }
}
