package com.sehatharian.controller;

import com.sehatharian.model.SessionAccess;
import com.sehatharian.model.UserSession;
import com.sehatharian.service.PengingatTidurService;
import com.sehatharian.service.TargetAirService;
import com.sehatharian.util.FontHelper;
import com.sehatharian.util.AnimationHelper;
import com.sehatharian.util.SceneNavigator;
import com.sehatharian.util.SoundEffects;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller Jadwal Tidur & Target Hidrasi Air SehatHarian.
 * Didesain ulang presisi mengacu pada JadwalTidur1.png, JadwalTidur2.png, JadwalTidur3.png dan PRD.
 */
public final class TidurAktualController implements AutoCloseable {

    private final SessionAccess access;
    private final UserSession session;
    private final PengingatTidurService reminders;
    private final SoundEffects sounds;
    private final SoundEffects.View soundView;
    private final TargetAirService targetAirService;

    @FXML private VBox page;

    private StackPane rootOverlay;
    private VBox mainScrollContainer;

    // State Jadwal Tidur
    private LocalTime jamBangun = LocalTime.of(6, 0);
    private LocalTime jamTidur = LocalTime.of(22, 0);
    private String nadaBangun = "sleep_gentle.wav";
    private String nadaTidur = "bell_reminder.wav";

    // Real-time clock widget
    private Timeline clockTimeline;
    private Label lblRealTimeClock;
    private Label lblClockStatus;
    private StackPane clockWidgetBox;

    // Labels Jam & Status
    private Label lblDisplayBangun;
    private Label lblDisplayTidur;
    private Label lblDisplayTotal;
    private Label lblBadgeStatusTidur;
    private Label lblDampakTidur;

    // State Hidrasi Air
    private int targetAirMl = 1200;
    private boolean targetAirLocked = false;
    private int ukuranGelasMl = 200;
    private Label lblTargetMlDisplay;
    private Button btnMinusAir;
    private Button btnPlusAir;
    private Button btnSimpanAir;
    private Label lblKebutuhanKali;
    private VBox jadwalMinumListBox;
    private Label lblCatatanAir;

    // Analog Clock Modal State
    private StackPane modalClockOverlay;
    private int pickerHour = 22;
    private int pickerMinute = 0;
    private boolean isSettingBangun = false;
    private Label lblPickerTimeDisplay;
    private Canvas clockCanvas;

    public TidurAktualController(UserSession session, SceneNavigator navigator) {
        this(session, navigator, null, null);
    }

    public TidurAktualController(UserSession session, SceneNavigator navigator, PengingatTidurService reminders, SoundEffects sounds) {
        this.session = Objects.requireNonNull(session);
        this.access = new SessionAccess(session);
        this.reminders = reminders;
        this.sounds = sounds;
        this.soundView = sounds != null ? sounds.forView() : null;
        this.targetAirService = new TargetAirService(access);
    }

    @FXML
    public void initialize() {
        FontHelper.installFonts();
        bukaHalaman();
    }

    public void reload() {
        bukaHalaman();
    }

    public void bukaHalaman() {
        if (page == null) return;
        page.getChildren().clear();
        page.setStyle("-fx-background-color: #F8FAFC; -fx-font-family: 'Montserrat', sans-serif;");

        rootOverlay = new StackPane();
        rootOverlay.setStyle("-fx-background-color: #F8FAFC;");

        mainScrollContainer = new VBox(28);
        mainScrollContainer.setPadding(new Insets(20, 32, 40, 32));
        mainScrollContainer.setMaxWidth(1160);

        // 1. Header Banner Tidur (BannerTidur.png / JadwalTidur1.png)
        VBox bannerTidur = buatBannerTidur();

        // 2. Real-time Clock Widget (Hijau Mint Siang vs Biru Malam)
        HBox realTimeClockRow = buatRealTimeClockRow();

        // 3. Tiga Kartu: Jadwal Bangun (Kuning), Jadwal Tidur (Biru Muda), Total Tidur (Mint)
        HBox tigaKartuRow = buatTigaKartuJadwal();

        // 4. Section Hidrasi Air Minum (BannerMinum.png, Target, Ukuran Gelas, Timeline, Catatan)
        VBox hidrasiSection = buatSectionHidrasi();

        mainScrollContainer.getChildren().addAll(bannerTidur, realTimeClockRow, tigaKartuRow, hidrasiSection);
        rootOverlay.getChildren().add(mainScrollContainer);

        page.getChildren().add(rootOverlay);

        mulaiRealTimeClock();
    }

    // =========================================================================
    // 1. BANNER JADWAL TIDUR
    // =========================================================================
    private VBox buatBannerTidur() {
        StackPane bannerStack = new StackPane();
        bannerStack.setPrefHeight(150);
        bannerStack.setMinHeight(140);
        bannerStack.setStyle("-fx-background-color: #162842; -fx-background-radius: 24;");

        try {
            var url = getClass().getResource("/images/JadwalTidur/BannerTidur.png");
            if (url != null) {
                ImageView bgImg = new ImageView(new Image(url.toExternalForm()));
                bgImg.setFitHeight(150);
                bgImg.fitWidthProperty().bind(bannerStack.widthProperty());
                Rectangle clip = new Rectangle();
                clip.setArcWidth(24);
                clip.setArcHeight(24);
                clip.widthProperty().bind(bannerStack.widthProperty());
                clip.heightProperty().bind(bannerStack.heightProperty());
                bgImg.setClip(clip);
                bannerStack.getChildren().add(bgImg);
            }
        } catch (Exception ignored) {}

        VBox textBox = new VBox(8);
        textBox.setAlignment(Pos.CENTER_LEFT);
        textBox.setPadding(new Insets(24, 36, 24, 36));

        Label lblTitle = new Label("Istirahat Hari Ini, Produktif Esok Hari");
        lblTitle.setFont(FontHelper.gliker(26));
        lblTitle.setStyle("-fx-text-fill: #9FE833; -fx-font-weight: bold;");

        Label lblSub = new Label("Tubuhmu bekerja keras seharian. Beri ia hadiah berupa tidur yang berkualitas.");
        lblSub.setFont(FontHelper.montserrat(14));
        lblSub.setStyle("-fx-text-fill: #E2E8F0;");
        lblSub.setWrapText(true);

        textBox.getChildren().addAll(lblTitle, lblSub);
        bannerStack.getChildren().add(textBox);

        return new VBox(bannerStack);
    }

    // =========================================================================
    // 2. REAL-TIME CLOCK WIDGET (HIJAU MINT SIANG VS BIRU MALAM)
    // Sesuai PRD: Pagi-siang mint dengan ilustrasi matahari, malam hari biru dengan bulan.
    // Jika waktu < 5 menit sebelum tidur -> "Waktu Tidur" + alarm.
    // Jika waktu < 5 menit sebelum bangun -> "Waktu Bangun" + alarm.
    // =========================================================================
    private HBox buatRealTimeClockRow() {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER);

        clockWidgetBox = new StackPane();
        clockWidgetBox.setMinHeight(110);
        clockWidgetBox.setPrefWidth(420);
        clockWidgetBox.setStyle("-fx-background-radius: 24; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 12, 0, 0, 4);");

        VBox inner = new VBox(6);
        inner.setAlignment(Pos.CENTER);
        inner.setPadding(new Insets(14, 24, 14, 24));

        lblClockStatus = new Label("Jam Saat Ini");
        lblClockStatus.setFont(FontHelper.montserratBold(13));

        lblRealTimeClock = new Label("00 : 00 : 00");
        lblRealTimeClock.setFont(FontHelper.gliker(34));

        inner.getChildren().addAll(lblClockStatus, lblRealTimeClock);
        clockWidgetBox.getChildren().add(inner);

        row.getChildren().add(clockWidgetBox);
        perbaruiDesainClockWidget(LocalTime.now());

        return row;
    }

    private void mulaiRealTimeClock() {
        if (clockTimeline != null) clockTimeline.stop();
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            LocalTime now = LocalTime.now();
            if (lblRealTimeClock != null) {
                lblRealTimeClock.setText(now.format(DateTimeFormatter.ofPattern("HH : mm : ss")));
                perbaruiDesainClockWidget(now);
            }
        }));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();
    }

    private void perbaruiDesainClockWidget(LocalTime now) {
        int nowMinutes = now.getHour() * 60 + now.getMinute();
        int tidurMinutes = jamTidur.getHour() * 60 + jamTidur.getMinute();
        int bangunMinutes = jamBangun.getHour() * 60 + jamBangun.getMinute();

        int diffTidur = Math.abs(nowMinutes - tidurMinutes);
        int diffBangun = Math.abs(nowMinutes - bangunMinutes);

        boolean isNight = (now.getHour() >= 18 || now.getHour() < 6);

        if (diffTidur <= 5) {
            lblClockStatus.setText("WAKTU TIDUR \u23F0");
            lblClockStatus.setStyle("-fx-text-fill: #FFFFFF;");
            lblRealTimeClock.setStyle("-fx-text-fill: #9FE833; -fx-font-weight: bold;");
            clockWidgetBox.setStyle("-fx-background-color: #1E3A8A; -fx-background-radius: 24; -fx-border-color: #9FE833; -fx-border-width: 2; -fx-border-radius: 24;");
        } else if (diffBangun <= 5) {
            lblClockStatus.setText("WAKTU BANGUN \u2600");
            lblClockStatus.setStyle("-fx-text-fill: #162842;");
            lblRealTimeClock.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");
            clockWidgetBox.setStyle("-fx-background-color: #A7F3D0; -fx-background-radius: 24; -fx-border-color: #059669; -fx-border-width: 2; -fx-border-radius: 24;");
        } else if (isNight) {
            lblClockStatus.setText("Jam Saat Ini (Malam \uD83C\uDF19)");
            lblClockStatus.setStyle("-fx-text-fill: #94A3B8;");
            lblRealTimeClock.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
            clockWidgetBox.setStyle("-fx-background-color: #162842; -fx-background-radius: 24;");
        } else {
            lblClockStatus.setText("Jam Saat Ini (Siang \u2600)");
            lblClockStatus.setStyle("-fx-text-fill: #065F46;");
            lblRealTimeClock.setStyle("-fx-text-fill: #064E3B; -fx-font-weight: bold;");
            clockWidgetBox.setStyle("-fx-background-color: #D1FAE5; -fx-background-radius: 24;");
        }
    }

    // =========================================================================
    // 3. TIGA KARTU: JADWAL BANGUN (Kuning), JADWAL TIDUR (Biru), TOTAL TIDUR (Mint)
    // =========================================================================
    private HBox buatTigaKartuJadwal() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);

        // KARTU 1: KUNING - JADWAL BANGUN
        VBox cardBangun = new VBox(14);
        cardBangun.setPadding(new Insets(20));
        cardBangun.setStyle("-fx-background-color: #FEF08A; -fx-background-radius: 24;");
        HBox.setHgrow(cardBangun, Priority.ALWAYS);

        Label lblTitleBangun = new Label("Jadwal Bangun");
        lblTitleBangun.setFont(FontHelper.gliker(18));
        lblTitleBangun.setStyle("-fx-text-fill: #713F12; -fx-font-weight: bold;");

        lblDisplayBangun = new Label(jamBangun.format(DateTimeFormatter.ofPattern("HH : mm")));
        lblDisplayBangun.setFont(FontHelper.gliker(32));
        lblDisplayBangun.setStyle("-fx-text-fill: #713F12;");

        Button btnAturBangun = new Button("ATUR \uD83D\uDD14");
        btnAturBangun.setFont(FontHelper.montserratBold(13));
        btnAturBangun.setMaxWidth(Double.MAX_VALUE);
        btnAturBangun.setPrefHeight(38);
        btnAturBangun.setStyle("-fx-background-color: #EAB308; -fx-text-fill: #FFFFFF; -fx-background-radius: 18; -fx-cursor: hand;");
        btnAturBangun.setOnAction(e -> bukaAnalogClockPicker(true));

        HBox audioRowBangun = buatAudioRow("sleep_gentle.wav");
        cardBangun.getChildren().addAll(lblTitleBangun, lblDisplayBangun, btnAturBangun, audioRowBangun);

        // KARTU 2: BIRU MUDA - JADWAL TIDUR
        VBox cardTidur = new VBox(14);
        cardTidur.setPadding(new Insets(20));
        cardTidur.setStyle("-fx-background-color: #BAE6FD; -fx-background-radius: 24;");
        HBox.setHgrow(cardTidur, Priority.ALWAYS);

        Label lblTitleTidur = new Label("Jadwal Tidur");
        lblTitleTidur.setFont(FontHelper.gliker(18));
        lblTitleTidur.setStyle("-fx-text-fill: #0369A1; -fx-font-weight: bold;");

        lblDisplayTidur = new Label(jamTidur.format(DateTimeFormatter.ofPattern("HH : mm")));
        lblDisplayTidur.setFont(FontHelper.gliker(32));
        lblDisplayTidur.setStyle("-fx-text-fill: #0369A1;");

        Button btnAturTidur = new Button("ATUR \uD83D\uDD14");
        btnAturTidur.setFont(FontHelper.montserratBold(13));
        btnAturTidur.setMaxWidth(Double.MAX_VALUE);
        btnAturTidur.setPrefHeight(38);
        btnAturTidur.setStyle("-fx-background-color: #0284C7; -fx-text-fill: #FFFFFF; -fx-background-radius: 18; -fx-cursor: hand;");
        btnAturTidur.setOnAction(e -> bukaAnalogClockPicker(false));

        HBox audioRowTidur = buatAudioRow("bell_reminder.wav");
        cardTidur.getChildren().addAll(lblTitleTidur, lblDisplayTidur, btnAturTidur, audioRowTidur);

        // KARTU 3: HIJAU MINT - TOTAL TIDUR & DAMPAK
        VBox cardTotal = new VBox(12);
        cardTotal.setPadding(new Insets(20));
        cardTotal.setStyle("-fx-background-color: #A7F3D0; -fx-background-radius: 24;");
        HBox.setHgrow(cardTotal, Priority.ALWAYS);

        Label lblTitleTotal = new Label("Total Tidur");
        lblTitleTotal.setFont(FontHelper.gliker(18));
        lblTitleTotal.setStyle("-fx-text-fill: #065F46; -fx-font-weight: bold;");

        lblDisplayTotal = new Label("8 Jam");
        lblDisplayTotal.setFont(FontHelper.gliker(30));
        lblDisplayTotal.setStyle("-fx-text-fill: #065F46;");

        lblBadgeStatusTidur = new Label("Sangat Baik \u2713");
        lblBadgeStatusTidur.setFont(FontHelper.montserratBold(13));
        lblBadgeStatusTidur.setStyle("-fx-background-color: #059669; -fx-text-fill: #FFFFFF; -fx-padding: 4 12; -fx-background-radius: 12;");

        lblDampakTidur = new Label("Waktu istirahat ideal, tubuh lebih segar dan fokus terjaga sepanjang hari.");
        lblDampakTidur.setFont(FontHelper.montserrat(11));
        lblDampakTidur.setStyle("-fx-text-fill: #047857;");
        lblDampakTidur.setWrapText(true);

        cardTotal.getChildren().addAll(lblTitleTotal, lblDisplayTotal, lblBadgeStatusTidur, lblDampakTidur);

        row.getChildren().addAll(cardBangun, cardTidur, cardTotal);
        hitungDanPerbaruiTotalTidur();

        return row;
    }

    private HBox buatAudioRow(String defaultTone) {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER_LEFT);

        Label lblNada = new Label("Nada: " + (defaultTone.contains("gentle") ? "Gentle Chime" : "Bell Reminder"));
        lblNada.setFont(FontHelper.montserrat(11));
        lblNada.setStyle("-fx-text-fill: #475569;");
        HBox.setHgrow(lblNada, Priority.ALWAYS);

        Button btnDengar = new Button("▶");
        btnDengar.setFont(FontHelper.montserratBold(10));
        btnDengar.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-background-radius: 10; -fx-cursor: hand;");
        btnDengar.setOnAction(e -> {
            if (soundView != null) soundView.play(SoundEffects.Efek.SUKSES);
        });

        box.getChildren().addAll(lblNada, btnDengar);
        return box;
    }

    private void hitungDanPerbaruiTotalTidur() {
        int minutesBed = jamTidur.getHour() * 60 + jamTidur.getMinute();
        int minutesWake = jamBangun.getHour() * 60 + jamBangun.getMinute();
        if (minutesWake <= minutesBed) minutesWake += 24 * 60;

        double totalHours = (minutesWake - minutesBed) / 60.0;
        int hours = (int) totalHours;
        int mins = (int) Math.round((totalHours - hours) * 60);

        String textHours = (mins > 0) ? String.format("%d Jam %d Mnt", hours, mins) : String.format("%d Jam", hours);
        if (lblDisplayTotal != null) lblDisplayTotal.setText(textHours);

        // Kategori & Dampak PRD
        if (lblBadgeStatusTidur != null && lblDampakTidur != null) {
            if (totalHours < 5.0) {
                lblBadgeStatusTidur.setText("Kurang !");
                lblBadgeStatusTidur.setStyle("-fx-background-color: #EF4444; -fx-text-fill: #FFFFFF; -fx-padding: 4 12; -fx-background-radius: 12;");
                lblDampakTidur.setText("Di bawah standar 5 jam: tubuh mudah lelah, sulit konsentrasi, dan suasana hati mudah terganggu. Evaluasi tidur mingguan diaktifkan.");
            } else if (totalHours < 7.0) {
                lblBadgeStatusTidur.setText("Cukup");
                lblBadgeStatusTidur.setStyle("-fx-background-color: #F59E0B; -fx-text-fill: #FFFFFF; -fx-padding: 4 12; -fx-background-radius: 12;");
                lblDampakTidur.setText("Memenuhi standar minimal, tetapi usahakan 7-9 jam agar metabolisme tubuh bekerja optimal.");
            } else if (totalHours <= 9.0) {
                lblBadgeStatusTidur.setText("Sangat Baik \u2713");
                lblBadgeStatusTidur.setStyle("-fx-background-color: #059669; -fx-text-fill: #FFFFFF; -fx-padding: 4 12; -fx-background-radius: 12;");
                lblDampakTidur.setText("Waktu istirahat ideal: tubuh lebih segar, fokus terjaga, dan daya tahan tubuh prima.");
            } else {
                lblBadgeStatusTidur.setText("Berlebih");
                lblBadgeStatusTidur.setStyle("-fx-background-color: #6366F1; -fx-text-fill: #FFFFFF; -fx-padding: 4 12; -fx-background-radius: 12;");
                lblDampakTidur.setText("Tidur lebih dari 9 jam dapat menyebabkan tubuh terasa lemas dan mengantuk sepanjang hari.");
            }
        }
    }

    // =========================================================================
    // 4. ANALOG CLOCK PICKER MODAL (JadwalTidur3.png)
    // Sesuai PRD: Memutar jarum jam dan menit, format 24 jam, tombol SETEL.
    // =========================================================================
    private void bukaAnalogClockPicker(boolean settingBangun) {
        this.isSettingBangun = settingBangun;
        LocalTime target = settingBangun ? jamBangun : jamTidur;
        this.pickerHour = target.getHour();
        this.pickerMinute = target.getMinute();

        modalClockOverlay = new StackPane();
        modalClockOverlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.75);");

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(24));
        box.setMaxWidth(380);
        box.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 20, 0, 0, 8);");

        Label lblTitle = new Label(settingBangun ? "Setel Jadwal Bangun" : "Setel Jadwal Tidur");
        lblTitle.setFont(FontHelper.gliker(20));
        lblTitle.setStyle("-fx-text-fill: #162842;");

        // Display Digital Besar
        lblPickerTimeDisplay = new Label(String.format("%02d : %02d", pickerHour, pickerMinute));
        lblPickerTimeDisplay.setFont(FontHelper.gliker(38));
        lblPickerTimeDisplay.setStyle("-fx-text-fill: #162842;");

        // Canvas Jam Analog Interaktif
        clockCanvas = new Canvas(240, 240);
        gambarAnalogClock();

        clockCanvas.setOnMouseClicked(e -> {
            prosesKlikAnalogClock(e.getX(), e.getY());
        });
        clockCanvas.setOnMouseDragged(e -> {
            prosesKlikAnalogClock(e.getX(), e.getY());
        });

        // Kontrol Cepat + dan - Jam/Menit
        HBox quickButtons = new HBox(12);
        quickButtons.setAlignment(Pos.CENTER);

        Button btnAddHour = new Button("+1 Jam");
        btnAddHour.setOnAction(e -> {
            pickerHour = (pickerHour + 1) % 24;
            updatePickerDisplay();
        });
        Button btnAddMin = new Button("+5 Mnt");
        btnAddMin.setOnAction(e -> {
            pickerMinute = (pickerMinute + 5) % 60;
            updatePickerDisplay();
        });
        quickButtons.getChildren().addAll(btnAddHour, btnAddMin);

        // Tombol SETEL (JadwalTidur3.png)
        Button btnSetel = new Button("SETEL");
        btnSetel.setFont(FontHelper.montserratBold(14));
        btnSetel.setMaxWidth(Double.MAX_VALUE);
        btnSetel.setPrefHeight(42);
        btnSetel.setStyle("-fx-background-color: #9FE833; -fx-text-fill: #162842; -fx-background-radius: 20; -fx-cursor: hand;");
        btnSetel.setOnAction(e -> {
            simpanWaktuDariPicker();
            tutupAnalogClockPicker();
        });

        box.getChildren().addAll(lblTitle, lblPickerTimeDisplay, clockCanvas, quickButtons, btnSetel);
        modalClockOverlay.getChildren().add(box);

        rootOverlay.getChildren().add(modalClockOverlay);
        AnimationHelper.fadeIn(modalClockOverlay, 200);
    }

    private void updatePickerDisplay() {
        lblPickerTimeDisplay.setText(String.format("%02d : %02d", pickerHour, pickerMinute));
        gambarAnalogClock();
    }

    private void prosesKlikAnalogClock(double x, double y) {
        double cx = 120, cy = 120;
        double dx = x - cx;
        double dy = y - cy;
        double angleRad = Math.atan2(dy, dx);
        double angleDeg = Math.toDegrees(angleRad) + 90.0;
        if (angleDeg < 0) angleDeg += 360.0;

        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 70) {
            // Lingkaran jam
            int h = (int) Math.round(angleDeg / 30.0) % 12;
            if (pickerHour >= 12) h += 12;
            pickerHour = h % 24;
        } else {
            // Lingkaran menit
            pickerMinute = ((int) Math.round(angleDeg / 6.0)) % 60;
        }
        updatePickerDisplay();
    }

    private void gambarAnalogClock() {
        GraphicsContext gc = clockCanvas.getGraphicsContext2D();
        double w = clockCanvas.getWidth();
        double h = clockCanvas.getHeight();
        double cx = w / 2, cy = h / 2;
        double radius = Math.min(cx, cy) - 10;

        gc.clearRect(0, 0, w, h);

        // Latar dial jam
        gc.setFill(Color.web("#F1F5F9"));
        gc.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(3);
        gc.strokeOval(cx - radius, cy - radius, radius * 2, radius * 2);

        // Angka 12 jam
        gc.setFill(Color.web("#162842"));
        gc.setFont(FontHelper.montserratBold(12));
        for (int i = 1; i <= 12; i++) {
            double angle = Math.toRadians((i * 30) - 90);
            double nx = cx + Math.cos(angle) * (radius - 22);
            double ny = cy + Math.sin(angle) * (radius - 22) + 4;
            gc.fillText(String.valueOf(i), nx - 4, ny);
        }

        // Jarum Jam
        double hourAngle = Math.toRadians(((pickerHour % 12) * 30 + pickerMinute * 0.5) - 90);
        double hx = cx + Math.cos(hourAngle) * (radius - 45);
        double hy = cy + Math.sin(hourAngle) * (radius - 45);
        gc.setStroke(Color.web("#162842"));
        gc.setLineWidth(5);
        gc.strokeLine(cx, cy, hx, hy);

        // Jarum Menit
        double minAngle = Math.toRadians((pickerMinute * 6) - 90);
        double mx = cx + Math.cos(minAngle) * (radius - 25);
        double my = cy + Math.sin(minAngle) * (radius - 25);
        gc.setStroke(Color.web("#059669"));
        gc.setLineWidth(3);
        gc.strokeLine(cx, cy, mx, my);

        // Titik Tengah
        gc.setFill(Color.web("#162842"));
        gc.fillOval(cx - 5, cy - 5, 10, 10);
    }

    private void simpanWaktuDariPicker() {
        LocalTime waktuDipilih = LocalTime.of(pickerHour, pickerMinute);
        if (isSettingBangun) {
            jamBangun = waktuDipilih;
            if (lblDisplayBangun != null) lblDisplayBangun.setText(jamBangun.format(DateTimeFormatter.ofPattern("HH : mm")));
        } else {
            jamTidur = waktuDipilih;
            if (lblDisplayTidur != null) lblDisplayTidur.setText(jamTidur.format(DateTimeFormatter.ofPattern("HH : mm")));
        }
        hitungDanPerbaruiTotalTidur();
        perbaruiJadwalMinumOtomatis();
        if (soundView != null) soundView.play(SoundEffects.Efek.SUKSES);
    }

    private void tutupAnalogClockPicker() {
        if (modalClockOverlay != null) {
            rootOverlay.getChildren().remove(modalClockOverlay);
            modalClockOverlay = null;
        }
    }

    // =========================================================================
    // 5. SECTION HIDRASI AIR MINUM (JadwalTidur1.png & JadwalTidur2.png)
    // Sesuai PRD: BannerMinum.png, Target satuan ml (- dan + per 100 ml),
    // tombol Simpan kunci target, pilihan ukuran gelas (150-600 ml),
    // kebutuhan harian X kali sehari, jadwal minum dengan "Sudah minum", catatan.
    // =========================================================================
    private VBox buatSectionHidrasi() {
        VBox section = new VBox(20);

        // Banner Minum (BannerMinum.png)
        StackPane bannerStack = new StackPane();
        bannerStack.setPrefHeight(140);
        bannerStack.setMinHeight(130);
        bannerStack.setStyle("-fx-background-color: #0284C7; -fx-background-radius: 24;");

        try {
            var url = getClass().getResource("/images/JadwalTidur/BannerMinum.png");
            if (url != null) {
                ImageView bgImg = new ImageView(new Image(url.toExternalForm()));
                bgImg.setFitHeight(140);
                bgImg.fitWidthProperty().bind(bannerStack.widthProperty());
                Rectangle clip = new Rectangle();
                clip.setArcWidth(24);
                clip.setArcHeight(24);
                clip.widthProperty().bind(bannerStack.widthProperty());
                clip.heightProperty().bind(bannerStack.heightProperty());
                bgImg.setClip(clip);
                bannerStack.getChildren().add(bgImg);
            }
        } catch (Exception ignored) {}

        VBox textBox = new VBox(6);
        textBox.setAlignment(Pos.CENTER_LEFT);
        textBox.setPadding(new Insets(24, 36, 24, 36));

        Label lblTitle = new Label("Cara termurah merawat tubuh adalah dengan segelas air putih");
        lblTitle.setFont(FontHelper.gliker(22));
        lblTitle.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
        lblTitle.setWrapText(true);

        textBox.getChildren().add(lblTitle);
        bannerStack.getChildren().add(textBox);

        // Baris Pengaturan Target & Gelas (JadwalTidur1.png & JadwalTidur2.png)
        HBox setupRow = new HBox(24);
        setupRow.setAlignment(Pos.CENTER_LEFT);

        // Target Box
        VBox targetBox = new VBox(10);
        targetBox.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 20; -fx-padding: 18; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 10, 0, 0, 4);");
        targetBox.setMinWidth(300);

        Label lblTargetTitle = new Label("TARGET HARIAN");
        lblTargetTitle.setFont(FontHelper.gliker(16));
        lblTargetTitle.setStyle("-fx-text-fill: #162842;");

        HBox stepper = new HBox(12);
        stepper.setAlignment(Pos.CENTER);

        btnMinusAir = new Button("-");
        btnMinusAir.setFont(FontHelper.montserratBold(18));
        btnMinusAir.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 12; -fx-min-width: 44; -fx-min-height: 44; -fx-cursor: hand;");
        btnMinusAir.setOnAction(e -> ubahTargetAir(-100));

        lblTargetMlDisplay = new Label(targetAirMl + " ML");
        lblTargetMlDisplay.setFont(FontHelper.gliker(26));
        lblTargetMlDisplay.setStyle("-fx-text-fill: #0284C7;");
        lblTargetMlDisplay.setMinWidth(120);
        lblTargetMlDisplay.setAlignment(Pos.CENTER);

        btnPlusAir = new Button("+");
        btnPlusAir.setFont(FontHelper.montserratBold(18));
        btnPlusAir.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 12; -fx-min-width: 44; -fx-min-height: 44; -fx-cursor: hand;");
        btnPlusAir.setOnAction(e -> ubahTargetAir(100));

        stepper.getChildren().addAll(btnMinusAir, lblTargetMlDisplay, btnPlusAir);

        btnSimpanAir = new Button("Simpan");
        btnSimpanAir.setFont(FontHelper.montserratBold(13));
        btnSimpanAir.setMaxWidth(Double.MAX_VALUE);
        btnSimpanAir.setPrefHeight(38);
        btnSimpanAir.setStyle("-fx-background-color: #9FE833; -fx-text-fill: #162842; -fx-background-radius: 18; -fx-cursor: hand;");
        btnSimpanAir.setOnAction(e -> simpanTargetAirTerkunci());

        targetBox.getChildren().addAll(lblTargetTitle, stepper, btnSimpanAir);

        // Pilihan Gelas / Botol
        VBox gelasBox = new VBox(10);
        gelasBox.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 20; -fx-padding: 18; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 10, 0, 0, 4);");
        HBox.setHgrow(gelasBox, Priority.ALWAYS);

        Label lblGelasTitle = new Label("PILIHAN UKURAN GELAS / BOTOL");
        lblGelasTitle.setFont(FontHelper.gliker(16));
        lblGelasTitle.setStyle("-fx-text-fill: #162842;");

        HBox options = new HBox(10);
        options.setAlignment(Pos.CENTER_LEFT);

        int[] ukuran = {150, 200, 250, 330, 500, 600};
        ToggleGroup tg = new ToggleGroup();

        for (int u : ukuran) {
            ToggleButton tb = new ToggleButton(u + " ml");
            tb.setToggleGroup(tg);
            tb.setFont(FontHelper.montserrat(12));
            tb.setSelected(u == ukuranGelasMl);
            tb.setStyle(u == ukuranGelasMl ? "-fx-background-color: #0284C7; -fx-text-fill: #FFFFFF; -fx-background-radius: 14;" : "-fx-background-color: #F1F5F9; -fx-text-fill: #162842; -fx-background-radius: 14;");
            tb.setOnAction(e -> {
                ukuranGelasMl = u;
                perbaruiJadwalMinumOtomatis();
            });
            options.getChildren().add(tb);
        }

        lblKebutuhanKali = new Label("Kebutuhan: " + hitungKebutuhanKali() + " kali sehari");
        lblKebutuhanKali.setFont(FontHelper.montserratBold(14));
        lblKebutuhanKali.setStyle("-fx-text-fill: #0284C7;");

        gelasBox.getChildren().addAll(lblGelasTitle, options, lblKebutuhanKali);

        setupRow.getChildren().addAll(targetBox, gelasBox);

        // Jadwal Minum Timeline
        VBox timelineBox = new VBox(12);
        timelineBox.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 20; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 10, 0, 0, 4);");

        Label lblTimelineTitle = new Label("Jadwal Minum Hari Ini");
        lblTimelineTitle.setFont(FontHelper.gliker(18));
        lblTimelineTitle.setStyle("-fx-text-fill: #162842;");

        jadwalMinumListBox = new VBox(10);
        perbaruiJadwalMinumOtomatis();

        timelineBox.getChildren().addAll(lblTimelineTitle, jadwalMinumListBox);

        // Catatan Evaluasi Hidrasi
        VBox noteBox = new VBox(8);
        noteBox.setStyle("-fx-background-color: #F0FDF4; -fx-background-radius: 18; -fx-padding: 16; -fx-border-color: #86EFAC; -fx-border-radius: 18;");

        Label lblCatatanTitle = new Label("CATATAN :");
        lblCatatanTitle.setFont(FontHelper.montserratBold(14));
        lblCatatanTitle.setStyle("-fx-text-fill: #166534;");

        lblCatatanAir = new Label(targetAirService.hitungCatatanHidrasi(800, targetAirMl));
        lblCatatanAir.setFont(FontHelper.montserrat(12));
        lblCatatanAir.setStyle("-fx-text-fill: #15803D;");
        lblCatatanAir.setWrapText(true);

        noteBox.getChildren().addAll(lblCatatanTitle, lblCatatanAir);

        section.getChildren().addAll(bannerStack, setupRow, timelineBox, noteBox);
        return section;
    }

    private int hitungKebutuhanKali() {
        return (int) Math.ceil((double) targetAirMl / ukuranGelasMl);
    }

    private void ubahTargetAir(int offset) {
        if (targetAirLocked) return;
        targetAirMl = Math.min(Math.max(targetAirMl + offset, 500), 5000);
        lblTargetMlDisplay.setText(targetAirMl + " ML");
        perbaruiJadwalMinumOtomatis();
    }

    private void simpanTargetAirTerkunci() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Simpan target " + targetAirMl + " ML? Setelah disimpan, target tidak dapat diubah hari ini.", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                targetAirLocked = true;
                btnMinusAir.setDisable(true);
                btnPlusAir.setDisable(true);
                btnSimpanAir.setText("Target Terkunci \u2713");
                btnSimpanAir.setDisable(true);
                btnSimpanAir.setStyle("-fx-background-color: #334155; -fx-text-fill: #94A3B8; -fx-background-radius: 18;");
                targetAirService.simpanDanKunciTarget(session.getUserId(), targetAirMl, ukuranGelasMl, jamBangun, jamTidur);
                if (soundView != null) soundView.play(SoundEffects.Efek.SUKSES);
            }
        });
    }

    private void perbaruiJadwalMinumOtomatis() {
        if (lblKebutuhanKali != null) {
            lblKebutuhanKali.setText("Kebutuhan: " + hitungKebutuhanKali() + " kali sehari (" + ukuranGelasMl + " ml/gelas)");
        }
        if (jadwalMinumListBox == null) return;
        jadwalMinumListBox.getChildren().clear();

        int kebutuhanKali = hitungKebutuhanKali();
        int menitBangun = jamBangun.getHour() * 60 + jamBangun.getMinute();
        int menitTidur = jamTidur.getHour() * 60 + jamTidur.getMinute();
        if (menitTidur <= menitBangun) menitTidur += 24 * 60;

        int interval = (menitTidur - menitBangun) / Math.max(1, kebutuhanKali);

        for (int i = 0; i < kebutuhanKali; i++) {
            int slot = (menitBangun + i * interval) % (24 * 60);
            LocalTime waktu = LocalTime.of(slot / 60, slot % 60);

            HBox slotRow = new HBox(16);
            slotRow.setAlignment(Pos.CENTER_LEFT);
            slotRow.setPadding(new Insets(10, 16, 10, 16));
            slotRow.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 14;");

            Label lblWaktu = new Label(waktu.format(DateTimeFormatter.ofPattern("HH : mm")));
            lblWaktu.setFont(FontHelper.montserratBold(14));
            lblWaktu.setStyle("-fx-text-fill: #162842;");
            lblWaktu.setMinWidth(70);

            Label lblTakaran = new Label(ukuranGelasMl + " ml air putih");
            lblTakaran.setFont(FontHelper.montserrat(13));
            lblTakaran.setStyle("-fx-text-fill: #64748B;");
            HBox.setHgrow(lblTakaran, Priority.ALWAYS);

            Button btnMinum = new Button("Sudah minum");
            btnMinum.setFont(FontHelper.montserratBold(12));
            btnMinum.setStyle("-fx-background-color: #0284C7; -fx-text-fill: #FFFFFF; -fx-background-radius: 12; -fx-cursor: hand;");
            btnMinum.setOnAction(e -> {
                btnMinum.setText("Selesai \u2713");
                btnMinum.setDisable(true);
                btnMinum.setStyle("-fx-background-color: #059669; -fx-text-fill: #FFFFFF; -fx-background-radius: 12;");
                if (soundView != null) soundView.play(SoundEffects.Efek.KLIK);
            });

            slotRow.getChildren().addAll(lblWaktu, lblTakaran, btnMinum);
            jadwalMinumListBox.getChildren().add(slotRow);
        }
    }

    @Override
    public void close() {
        if (clockTimeline != null) {
            clockTimeline.stop();
            clockTimeline = null;
        }
        tutupAnalogClockPicker();
    }
}
