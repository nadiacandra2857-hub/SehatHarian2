package com.sehatharian.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Absensi {
    private int id;
    private int penggunaId;
    private LocalDate tanggal;
    private LocalDate periodeMulai;
    private LocalDateTime createdAt;

    public Absensi() {}

    public Absensi(int id, int penggunaId, LocalDate tanggal, LocalDate periodeMulai) {
        this.id = id;
        this.penggunaId = penggunaId;
        this.tanggal = tanggal;
        this.periodeMulai = periodeMulai;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPenggunaId() { return penggunaId; }
    public void setPenggunaId(int penggunaId) { this.penggunaId = penggunaId; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public LocalDate getPeriodeMulai() { return periodeMulai; }
    public void setPeriodeMulai(LocalDate periodeMulai) { this.periodeMulai = periodeMulai; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
