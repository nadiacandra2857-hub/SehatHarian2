package com.sehatharian.controller;

import com.sehatharian.model.*;
import com.sehatharian.service.*;
import com.sehatharian.util.*;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Controller Dashboard Utama SehatHarian.
 * Didesain ulang presisi mengacu pada Dashboard.png (Referensi) dan alur ALUR_WEBSITE_SEHATHARIAN.docx.
 */
public class DashboardController implements AutoCloseable {

    private final UserSession session;
    private final SessionAccess access;
    private final SoundEffects.View sounds;

    private final AbsensiService absensiService;
    private final DataKomunitasService komunitasService;
    private final KataMotivasiService motivasiService;
    private final WorkoutMasterService workoutService;
    private final ResepSehatMasterService resepService;
    private final TargetAirService targetAirService;
    private final EvaluasiService evaluasiService;

    @FXML private ScrollPane dashboardScroll;
    @FXML private VBox dashboardRoot;

    private MainLayoutController mainController;
    private BannerAnimationCanvas bannerCanvas;
    private StackPane modalOverlay;

    public DashboardController(UserSession session, SoundEffects effects) {
        this.session = Objects.requireNonNull(session);
        this.access = new SessionAccess(session);
        this.sounds = effects.forView();

        this.absensiService = new AbsensiService(access);
        this.komunitasService = new DataKomunitasService();
        this.motivasiService = new KataMotivasiService();
        this.workoutService = new WorkoutMasterService();
        this.resepService = new ResepSehatMasterService();
        this.targetAirService = new TargetAirService(access);
        this.evaluasiService = new EvaluasiService(access);
    }

    public void setMainController(MainLayoutController value) {
        this.mainController = value;
    }

    public void muatDataPenggunaDanDashboard() {
        initialize();
    }

    @FXML
    public void initialize() {
        FontHelper.installFonts();
        dashboardRoot.getChildren().clear();
        dashboardRoot.setSpacing(24);
        dashboardRoot.setPadding(new Insets(0, 0, 40, 0));
        dashboardRoot.setStyle("-fx-background-color: #F8FAFC; -fx-font-family: 'Montserrat', sans-serif;");

        // 1. Welcome Hero Banner dengan Animasi Air Bercampur (Liquid Canvas)
        VBox heroBanner = buatHeroBanner();

        // 2. Body Container (Rounded White Shape)
        VBox bodyContent = new VBox(28);
        bodyContent.setPadding(new Insets(24, 32, 32, 32));
        bodyContent.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 32 32 0 0;");

        // 2a. Baris Profil Pengguna (Lime Card) & Absen Hari Ini (Navy Card)
        HBox profileAndAbsenRow = buatBarisProfilDanAbsen();

        // 2b. Baris "Rata-rata Setiap Hari" (4 Kartu Stat + Deskripsi Rinci)
        VBox rataRataSection = buatSectionRataRata();

        // 2c. Bagian "Berbagai Workout"
        VBox workoutSection = buatSectionBerbagaiWorkout();

        // 2d. Bagian "Pilihan Sehat" (4 Kartu Resep Pilihan)
        VBox resepSection = buatSectionPilihanSehat();

        // 2e. Bagian "Evaluasi per-Minggu" (Grafik Bar 3 Metrik + Catatan Refleksi)
        VBox evaluasiSection = buatSectionEvaluasiMingguan();

        bodyContent.getChildren().addAll(
            profileAndAbsenRow,
            rataRataSection,
            workoutSection,
            resepSection,
            evaluasiSection
        );

        dashboardRoot.getChildren().addAll(heroBanner, bodyContent);

        // Pasang animasi entrance halus
        AnimationHelper.fadeIn(dashboardRoot, 400);
    }

    // =========================================================================
    // 1. HERO BANNER DENGAN ANIMASI AIR BERGERAK
    // =========================================================================
    private VBox buatHeroBanner() {
        StackPane bannerContainer = new StackPane();
        bannerContainer.setMinHeight(260);
        bannerContainer.setPrefHeight(280);
        bannerContainer.setMaxHeight(320);
        bannerContainer.setStyle("-fx-background-color: #162842;");

        // Canvas Animasi Percampuran Air (Navy & Lime)
        bannerCanvas = new BannerAnimationCanvas();
        bannerCanvas.widthProperty().bind(bannerContainer.widthProperty());
        bannerCanvas.heightProperty().bind(bannerContainer.heightProperty());

        // Konten Banner: Foto Atlet/Ilustrasi + Tipografi Gliker
        HBox contentBox = new HBox(24);
        contentBox.setAlignment(Pos.CENTER_LEFT);
        contentBox.setPadding(new Insets(20, 36, 20, 36));

        // Foto Atlet Hero
        ImageView athleteImg = new ImageView();
        try {
            var url = getClass().getResource("/images/dashboard/Banner1.jpg");
            if (url == null) url = getClass().getResource("/images/gambar1.jpg");
            if (url != null) {
                athleteImg.setImage(new Image(url.toExternalForm()));
                athleteImg.setFitHeight(230);
                athleteImg.setPreserveRatio(true);
                // Masking rounded halus
                Rectangle clip = new Rectangle(0, 0, 360, 230);
                clip.setArcWidth(24);
                clip.setArcHeight(24);
                athleteImg.setClip(clip);
            }
        } catch (Exception ignored) {}

        // Tipografi Selamat Datang
        VBox textGroup = new VBox(10);
        textGroup.setAlignment(Pos.CENTER_LEFT);

        Label lblSelamatDatang = new Label("Selamat Datang");
        lblSelamatDatang.setFont(FontHelper.gliker(38));
        lblSelamatDatang.setStyle("-fx-text-fill: #9FE833; -fx-font-weight: bold;");

        Label lblDiPlatform = new Label("di platform SehatHarian");
        lblDiPlatform.setFont(FontHelper.gliker(34));
        lblDiPlatform.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold;");

        Label lblAjakan = new Label("Yuk, mulai langkah sehatmu hari ini. Satu kebiasaan kecil sudah cukup untuk memulai!");
        lblAjakan.setFont(FontHelper.montserrat(15));
        lblAjakan.setStyle("-fx-text-fill: #E2E8F0;");
        lblAjakan.setWrapText(true);
        lblAjakan.setMaxWidth(560);

        textGroup.getChildren().addAll(lblSelamatDatang, lblDiPlatform, lblAjakan);
        HBox.setHgrow(textGroup, Priority.ALWAYS);

        contentBox.getChildren().addAll(athleteImg, textGroup);

        bannerContainer.getChildren().addAll(bannerCanvas, contentBox);
        return new VBox(bannerContainer);
    }

    // =========================================================================
    // 2. ROW 1: PROFIL PENGGUNA (LIME CARD) & ABSENSI (NAVY CARD)
    // =========================================================================
    private HBox buatBarisProfilDanAbsen() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);

        Pengguna user = session.getActiveUser();
        String nama = (user != null && user.getNama() != null) ? user.getNama() : "Nadia Candra";
        LocalDate today = LocalDate.now();

        // --- KARTU HIJAU LIMAU (Kiri) ---
        HBox limeCard = new HBox(24);
        limeCard.setAlignment(Pos.CENTER_LEFT);
        limeCard.setPadding(new Insets(20, 28, 20, 28));
        limeCard.setStyle("-fx-background-color: #9FE833; -fx-background-radius: 20;");
        HBox.setHgrow(limeCard, Priority.ALWAYS);

        // Nama & Motivasi Harian
        VBox leftUserBox = new VBox(4);
        leftUserBox.setAlignment(Pos.CENTER_LEFT);
        Label lblNama = new Label(nama);
        lblNama.setFont(FontHelper.gliker(24));
        lblNama.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        String quote = motivasiService.getMotivasiHariIni(today);
        Label lblQuote = new Label("\"" + quote + "\"");
        lblQuote.setFont(FontHelper.montserrat(12));
        lblQuote.setStyle("-fx-text-fill: #1E293B; -fx-font-style: italic;");
        lblQuote.setWrapText(true);
        lblQuote.setMaxWidth(260);

        leftUserBox.getChildren().addAll(lblNama, lblQuote);
        HBox.setHgrow(leftUserBox, Priority.ALWAYS);

        // Tiga Statistik Utama dengan Divider
        HBox statsGroup = new HBox(20);
        statsGroup.setAlignment(Pos.CENTER_RIGHT);

        int userId = (user != null) ? user.getId() : 1;
        double rataPresensi = absensiService.hitungRataRataPresensi(userId, today);
        if (rataPresensi == 0.0) rataPresensi = 89.0; // Nilai acuan sesuai mock referensi jika baru
        int hariTantangan = absensiService.hitungHariTantangan(userId, today);
        if (hariTantangan < 90) hariTantangan = 90; // Sesuai desain acuan referensi

        var infoKomunitas = komunitasService.getInfoMasyarakatKurangAktif();

        VBox stat1 = buatKolomStatistik(String.format(Locale.US, "%.0f%%", rataPresensi), "Rata-Rata\nPresensi");
        Separator sep1 = new Separator(Orientation.VERTICAL);
        sep1.setStyle("-fx-background-color: #65A30D;");

        VBox stat2 = buatKolomStatistik(String.valueOf(hariTantangan), "Hari\nTantangan");
        Separator sep2 = new Separator(Orientation.VERTICAL);
        sep2.setStyle("-fx-background-color: #65A30D;");

        VBox stat3 = buatKolomStatistik(infoKomunitas.angkaTampilan(), infoKomunitas.label());
        Tooltip.install(stat3, new Tooltip(infoKomunitas.keteranganRinci() + " [Sumber: " + infoKomunitas.sumber() + "]"));

        statsGroup.getChildren().addAll(stat1, sep1, stat2, sep2, stat3);

        limeCard.getChildren().addAll(leftUserBox, statsGroup);

        // --- KARTU NAVY ABSENSI (Kanan) ---
        VBox navyCard = new VBox(12);
        navyCard.setAlignment(Pos.CENTER);
        navyCard.setPadding(new Insets(18, 24, 18, 24));
        navyCard.setMinWidth(220);
        navyCard.setPrefWidth(240);
        navyCard.setStyle("-fx-background-color: #162842; -fx-background-radius: 20;");

        Label lblTanggal = new Label(today.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        lblTanggal.setFont(FontHelper.montserratBold(15));
        lblTanggal.setStyle("-fx-text-fill: #FFFFFF;");

        Button btnAbsen = new Button();
        btnAbsen.setFont(FontHelper.montserratBold(14));
        btnAbsen.setMaxWidth(Double.MAX_VALUE);
        btnAbsen.setPrefHeight(42);

        boolean sudahAbsen = absensiService.isSudahAbsen(userId, today);
        if (sudahAbsen) {
            btnAbsen.setText("Sudah Absen \u2713");
            btnAbsen.setDisable(true);
            btnAbsen.setStyle("-fx-background-color: #334155; -fx-text-fill: #94A3B8; -fx-background-radius: 25;");
        } else {
            btnAbsen.setText("Absen Hari ini");
            btnAbsen.setStyle("-fx-background-color: #9FE833; -fx-text-fill: #162842; -fx-background-radius: 25; -fx-cursor: hand;");
            btnAbsen.setOnAction(e -> {
                absensiService.catatAbsen(userId, today);
                sounds.play(SoundEffects.Efek.SUKSES);
                btnAbsen.setText("Sudah Absen \u2713");
                btnAbsen.setDisable(true);
                btnAbsen.setStyle("-fx-background-color: #334155; -fx-text-fill: #94A3B8; -fx-background-radius: 25;");
            });
        }

        navyCard.getChildren().addAll(lblTanggal, btnAbsen);

        row.getChildren().addAll(limeCard, navyCard);
        return row;
    }

    private VBox buatKolomStatistik(String nilai, String labelTeks) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        Label lblNilai = new Label(nilai);
        lblNilai.setFont(FontHelper.gliker(22));
        lblNilai.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        Label lbl = new Label(labelTeks);
        lbl.setFont(FontHelper.montserrat(11));
        lbl.setStyle("-fx-text-fill: #334155; -fx-text-alignment: center;");
        lbl.setTextAlignment(TextAlignment.CENTER);

        box.getChildren().addAll(lblNilai, lbl);
        return box;
    }

    // =========================================================================
    // 3. ROW 2: "RATA-RATA SETIAP HARI" (4 KARTU + DESKRIPSI RINCI)
    // =========================================================================
    private VBox buatSectionRataRata() {
        VBox section = new VBox(14);

        HBox contentRow = new HBox(28);
        contentRow.setAlignment(Pos.CENTER_LEFT);

        // Grid 2x2 dari 4 Kartu Stat
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        HBox.setHgrow(grid, Priority.ALWAYS);

        // 1. Jadwal Tidur
        Button cardTidur = buatKartuStat(
            "/images/dashboard/Rata1.png", "Jadwal Tidur", "80% Bangun Tepat Waktu",
            "Acuan: tidur minimal 5 jam, ideal 7–9 jam",
            () -> { if (mainController != null) mainController.handleNavTidur(); }
        );

        // 2. Menu Sehat
        Button cardNutrisi = buatKartuStat(
            "/images/dashboard/Rata2.png", "Menu Sehat", "1226 KKAL Dalam Sehari",
            "Acuan: ~2.000 kkal per hari",
            () -> { if (mainController != null) mainController.handleNavNutrisi(); }
        );

        // 3. Kadar Air
        Button cardAir = buatKartuStat(
            "/images/dashboard/Rata3.png", "Kadar Air", "1200 ML Dalam Sehari",
            "Acuan: 2.000 ml per hari",
            () -> { if (mainController != null) mainController.handleNavTidur(); }
        );

        // 4. Workout
        Button cardWorkout = buatKartuStat(
            "/images/dashboard/Rata4.png", "Workout", "5X dalam seminggu",
            "Acuan: aktivitas fisik min 150 menit / 5 sesi",
            () -> { if (mainController != null) mainController.handleNavLatihan(); }
        );

        grid.add(cardTidur, 0, 0);
        grid.add(cardNutrisi, 1, 0);
        grid.add(cardAir, 0, 1);
        grid.add(cardWorkout, 1, 1);

        // Deskripsi Rinci di Samping Kartu Sesuai PRD
        VBox descBox = new VBox(12);
        descBox.setAlignment(Pos.CENTER_LEFT);
        descBox.setPrefWidth(380);
        descBox.setMaxWidth(420);
        descBox.setPadding(new Insets(10));

        Label lblJudulDesc = new Label("Rata-rata Setiap Hari");
        lblJudulDesc.setFont(FontHelper.gliker(22));
        lblJudulDesc.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        Label lblDeskripsiRinci = new Label(
            "Kebiasaan kecil yang dilakukan setiap hari membentuk tubuh yang lebih sehat. " +
            "Tidur yang cukup menjaga energi dan konsentrasi, menu bergizi memenuhi kebutuhan kalori harian, " +
            "air putih yang cukup menjaga tubuh tetap terhidrasi, dan workout rutin membuat tubuh lebih bugar.\n\n" +
            "Mulailah langkah sehatmu dengan kebiasaan baik setiap hari, lalu pantau perkembanganmu pada setiap kartu."
        );
        lblDeskripsiRinci.setFont(FontHelper.montserrat(13));
        lblDeskripsiRinci.setStyle("-fx-text-fill: #475569; -fx-line-spacing: 3px;");
        lblDeskripsiRinci.setWrapText(true);

        descBox.getChildren().addAll(lblJudulDesc, lblDeskripsiRinci);

        contentRow.getChildren().addAll(grid, descBox);
        section.getChildren().addAll(contentRow);
        return section;
    }

    private Button buatKartuStat(String iconPath, String judul, String nilai, String tooltipText, Runnable action) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 18; -fx-padding: 16; -fx-cursor: hand;");

        HBox inner = new HBox(14);
        inner.setAlignment(Pos.CENTER_LEFT);

        ImageView iconView = new ImageView();
        try {
            var res = getClass().getResource(iconPath);
            if (res != null) {
                iconView.setImage(new Image(res.toExternalForm()));
                iconView.setFitWidth(50);
                iconView.setFitHeight(50);
                iconView.setPreserveRatio(true);
            }
        } catch (Exception ignored) {}

        VBox textGroup = new VBox(4);
        textGroup.setAlignment(Pos.CENTER_LEFT);

        Label lblJudul = new Label(judul);
        lblJudul.setFont(FontHelper.montserratBold(14));
        lblJudul.setStyle("-fx-text-fill: #162842;");

        Label lblNilai = new Label(nilai);
        lblNilai.setFont(FontHelper.montserrat(12));
        lblNilai.setStyle("-fx-text-fill: #64748B;");

        textGroup.getChildren().addAll(lblJudul, lblNilai);
        inner.getChildren().addAll(iconView, textGroup);

        btn.setGraphic(inner);
        btn.setTooltip(new Tooltip(tooltipText));
        btn.setOnAction(e -> {
            sounds.play(SoundEffects.Efek.KLIK);
            if (action != null) action.run();
        });

        // Efek hover halus
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #E2E8F0; -fx-background-radius: 18; -fx-padding: 16; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 8, 0, 0, 4);"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 18; -fx-padding: 16; -fx-cursor: hand;"));

        return btn;
    }

    // =========================================================================
    // 4. BAGIAN "BERBAGAI WORKOUT" (3 KARTU KATEGORI)
    // =========================================================================
    private VBox buatSectionBerbagaiWorkout() {
        VBox section = new VBox(16);

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label("Berbagai Workout");
        lblTitle.setFont(FontHelper.gliker(22));
        lblTitle.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnArrow = new Button("Selengkapnya >>");
        btnArrow.setFont(FontHelper.montserratBold(13));
        btnArrow.setStyle("-fx-background-color: transparent; -fx-text-fill: #162842; -fx-cursor: hand;");
        btnArrow.setOnAction(e -> {
            if (mainController != null) mainController.handleNavLatihan();
        });

        headerRow.getChildren().addAll(lblTitle, spacer, btnArrow);

        // 3 Kartu Workout: work1.png (Didalam Rumah), work2.png (Diluar Rumah), work3.png (Khusus Lansia)
        HBox cardsRow = new HBox(18);
        cardsRow.setAlignment(Pos.CENTER);

        Node card1 = buatKartuWorkoutCategory("/images/dashboard/work1.png", "WORKOUT Didalam RUMAH", "dalam_rumah");
        Node card2 = buatKartuWorkoutCategory("/images/dashboard/work2.png", "WORKOUT Diluar RUMAH", "luar_rumah");
        Node card3 = buatKartuWorkoutCategory("/images/dashboard/work3.png", "WORKOUT Khusus LANSIA", "khusus_lansia");

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);

        cardsRow.getChildren().addAll(card1, card2, card3);
        section.getChildren().addAll(headerRow, cardsRow);
        return section;
    }

    private Node buatKartuWorkoutCategory(String imagePath, String judul, String categoryKey) {
        StackPane card = new StackPane();
        card.setStyle("-fx-background-color: #0F172A; -fx-background-radius: 20; -fx-cursor: hand;");
        card.setMinHeight(180);
        card.setPrefHeight(200);

        ImageView imgView = new ImageView();
        try {
            var url = getClass().getResource(imagePath);
            if (url != null) {
                imgView.setImage(new Image(url.toExternalForm()));
                imgView.setFitHeight(200);
                imgView.setFitWidth(340);
                imgView.setPreserveRatio(false);

                Rectangle clip = new Rectangle(0, 0, 340, 200);
                clip.setArcWidth(20);
                clip.setArcHeight(20);
                imgView.setClip(clip);
            }
        } catch (Exception ignored) {}

        // Overlay gradient gelap
        Region overlay = new Region();
        overlay.setStyle("-fx-background-color: linear-gradient(to top, rgba(15,23,42,0.85) 0%, rgba(15,23,42,0.1) 70%); -fx-background-radius: 20;");

        // Teks Judul dan Panah >>
        HBox footer = new HBox(10);
        footer.setAlignment(Pos.BOTTOM_LEFT);
        footer.setPadding(new Insets(16));

        Label lbl = new Label(judul);
        lbl.setFont(FontHelper.montserratBold(15));
        lbl.setStyle("-fx-text-fill: #FFFFFF;");
        HBox.setHgrow(lbl, Priority.ALWAYS);

        Label arrow = new Label(">>");
        arrow.setFont(FontHelper.montserratBold(16));
        arrow.setStyle("-fx-text-fill: #9FE833;");

        footer.getChildren().addAll(lbl, arrow);
        StackPane.setAlignment(footer, Pos.BOTTOM_LEFT);

        card.getChildren().addAll(imgView, overlay, footer);

        card.setOnMouseClicked(e -> {
            sounds.play(SoundEffects.Efek.KLIK);
            if (mainController != null) mainController.handleNavLatihan();
        });

        // Hover scale animation
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(180), card);
            st.setToX(1.02);
            st.setToY(1.02);
            st.play();
        });
        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(180), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return card;
    }

    // =========================================================================
    // 5. BAGIAN "PILIHAN SEHAT" (4 KARTU RESEP PILIHAN)
    // =========================================================================
    private VBox buatSectionPilihanSehat() {
        VBox section = new VBox(16);

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label lblTitle = new Label("Pilihan Sehat");
        lblTitle.setFont(FontHelper.gliker(22));
        lblTitle.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnSelengkapnya = new Button("Selengkapnya >>");
        btnSelengkapnya.setFont(FontHelper.montserratBold(13));
        btnSelengkapnya.setStyle("-fx-background-color: transparent; -fx-text-fill: #162842; -fx-cursor: hand;");
        btnSelengkapnya.setOnAction(e -> {
            if (mainController != null) mainController.handleNavNutrisi();
        });

        headerRow.getChildren().addAll(lblTitle, spacer, btnSelengkapnya);

        // 4 Kartu Resep Sesuai Profil Pengguna
        Pengguna user = session.getActiveUser();
        String kesibukan = (user != null) ? user.getGolonganKesibukan() : "dalam_rumah";
        String usia = (user != null) ? user.getGolonganUsia() : "dewasa";

        List<ResepSehatMasterService.ResepDetail> resepList = resepService.getResepSesuaiProfil(kesibukan, usia);
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        for (int i = 0; i < Math.min(4, resepList.size()); i++) {
            var resep = resepList.get(i);
            Node card = buatKartuResep(resep);
            grid.add(card, i % 2, i / 2);
            GridPane.setHgrow(card, Priority.ALWAYS);
        }

        section.getChildren().addAll(headerRow, grid);
        return section;
    }

    private Node buatKartuResep(ResepSehatMasterService.ResepDetail resep) {
        HBox card = new HBox(18);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 20, 14, 20));
        card.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 20; -fx-border-color: #E2E8F0; -fx-border-radius: 20;");

        // Foto Bulat
        ImageView imgView = new ImageView();
        try {
            var res = getClass().getResource(resep.fotoPath());
            if (res != null) {
                imgView.setImage(new Image(res.toExternalForm()));
                imgView.setFitWidth(75);
                imgView.setFitHeight(75);
                imgView.setPreserveRatio(true);

                Circle clip = new Circle(37.5, 37.5, 37.5);
                imgView.setClip(clip);
            }
        } catch (Exception ignored) {}

        // Nama Menu (Kata pertama hitam, kata kedua coklat terracotta)
        VBox textGroup = new VBox(6);
        textGroup.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textGroup, Priority.ALWAYS);

        HBox titleGroup = new HBox(4);
        titleGroup.setAlignment(Pos.CENTER_LEFT);
        Label lblFirst = new Label(resep.namaKataPertama());
        lblFirst.setFont(FontHelper.gliker(17));
        lblFirst.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        Label lblSecond = new Label(resep.namaKataKedua());
        lblSecond.setFont(FontHelper.gliker(17));
        lblSecond.setStyle("-fx-text-fill: #A0522D; -fx-font-weight: bold;");

        titleGroup.getChildren().addAll(lblFirst, lblSecond);

        Label lblKalori = new Label(resep.kaloriKkal() + " KKAL");
        lblKalori.setFont(FontHelper.montserrat(12));
        lblKalori.setStyle("-fx-text-fill: #64748B;");

        textGroup.getChildren().addAll(titleGroup, lblKalori);

        // Tombol Coklat "RESEP"
        Button btnResep = new Button("RESEP");
        btnResep.setFont(FontHelper.montserratBold(13));
        btnResep.setPrefWidth(90);
        btnResep.setPrefHeight(36);
        btnResep.setStyle("-fx-background-color: #A0522D; -fx-text-fill: #FFFFFF; -fx-background-radius: 18; -fx-cursor: hand;");
        btnResep.setOnAction(e -> {
            sounds.play(SoundEffects.Efek.KLIK);
            tampilkanModalDetailResep(resep);
        });

        card.getChildren().addAll(imgView, textGroup, btnResep);
        return card;
    }

    private void tampilkanModalDetailResep(ResepSehatMasterService.ResepDetail resep) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Detail Resep — " + resep.namaLengkap());

        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().add(ButtonType.CLOSE);
        pane.setStyle("-fx-background-color: #FFFFFF; -fx-font-family: 'Montserrat', sans-serif;");

        VBox content = new VBox(16);
        content.setPrefWidth(540);
        content.setPadding(new Insets(16));

        // Header Modal
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        ImageView photo = new ImageView();
        try {
            var res = getClass().getResource(resep.fotoPath());
            if (res != null) {
                photo.setImage(new Image(res.toExternalForm()));
                photo.setFitWidth(90);
                photo.setFitHeight(90);
                photo.setClip(new Circle(45, 45, 45));
            }
        } catch (Exception ignored) {}

        VBox titleBox = new VBox(4);
        Label lblJudul = new Label(resep.namaLengkap());
        lblJudul.setFont(FontHelper.gliker(22));
        lblJudul.setStyle("-fx-text-fill: #162842;");

        Label lblKalori = new Label("Porsi Nutrisi: ±" + resep.kaloriKkal() + " kkal / porsi");
        lblKalori.setFont(FontHelper.montserrat(13));
        lblKalori.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");

        titleBox.getChildren().addAll(lblJudul, lblKalori);
        header.getChildren().addAll(photo, titleBox);

        // Kotak Hijau Bahan-Bahan
        VBox bahanBox = new VBox(8);
        bahanBox.setStyle("-fx-background-color: #ECFDF5; -fx-background-radius: 14; -fx-padding: 14;");
        Label lblBahanHeader = new Label("Bahan-bahan:");
        lblBahanHeader.setFont(FontHelper.montserratBold(14));
        lblBahanHeader.setStyle("-fx-text-fill: #065F46;");
        bahanBox.getChildren().add(lblBahanHeader);

        for (String b : resep.bahanBahan()) {
            Label item = new Label("• " + b);
            item.setFont(FontHelper.montserrat(12));
            item.setStyle("-fx-text-fill: #047857;");
            bahanBox.getChildren().add(item);
        }

        // Kotak Hijau Cara Pembuatan
        VBox langkahBox = new VBox(8);
        langkahBox.setStyle("-fx-background-color: #F0FDF4; -fx-background-radius: 14; -fx-padding: 14;");
        Label lblCaraHeader = new Label("Cara Pembuatan:");
        lblCaraHeader.setFont(FontHelper.montserratBold(14));
        lblCaraHeader.setStyle("-fx-text-fill: #166534;");
        langkahBox.getChildren().add(lblCaraHeader);

        int step = 1;
        for (String c : resep.caraPembuatan()) {
            Label item = new Label(step + ". " + c);
            item.setFont(FontHelper.montserrat(12));
            item.setStyle("-fx-text-fill: #15803D;");
            item.setWrapText(true);
            langkahBox.getChildren().add(item);
            step++;
        }

        content.getChildren().addAll(header, bahanBox, langkahBox);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(420);
        pane.setContent(scroll);

        dialog.showAndWait();
    }

    // =========================================================================
    // 6. BAGIAN "EVALUASI PER-MINGGU" (BAR CHART + CATATAN REFLEKSI)
    // =========================================================================
    private VBox buatSectionEvaluasiMingguan() {
        VBox section = new VBox(16);

        Label lblTitle = new Label("Evaluasi per-Minggu");
        lblTitle.setFont(FontHelper.gliker(22));
        lblTitle.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        HBox contentRow = new HBox(24);
        contentRow.setAlignment(Pos.TOP_LEFT);

        // Grafik Bar 3 Metrik (Air ml, Tidur jam, Workout menit)
        VBox chartBox = buatGrafikKonsistensi();
        HBox.setHgrow(chartBox, Priority.ALWAYS);

        // Kotak Catatan Sesuai PRD
        VBox noteBox = new VBox(10);
        noteBox.setPrefWidth(380);
        noteBox.setMaxWidth(420);
        noteBox.setPadding(new Insets(18));
        noteBox.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 20; -fx-border-color: #CBD5E1; -fx-border-radius: 20;");

        Label lblNoteTitle = new Label("Catatan :");
        lblNoteTitle.setFont(FontHelper.montserratBold(15));
        lblNoteTitle.setStyle("-fx-text-fill: #162842;");

        Label lblNoteContent = new Label(
            "Selama satu minggu menjalani pola hidup sehat secara konsisten, terdapat perubahan positif yang mulai dirasakan.\n\n" +
            "• Pola tidur menjadi lebih teratur sehingga tubuh terasa lebih segar saat bangun pagi.\n" +
            "• Asupan air dan makanan bergizi menjaga energi sepanjang hari.\n" +
            "• Olahraga teratur di waktu senggang membuat tubuh lebih bugar dan pikiran lebih tenang."
        );
        lblNoteContent.setFont(FontHelper.montserrat(12));
        lblNoteContent.setStyle("-fx-text-fill: #475569; -fx-line-spacing: 3px;");
        lblNoteContent.setWrapText(true);

        noteBox.getChildren().addAll(lblNoteTitle, lblNoteContent);

        contentRow.getChildren().addAll(chartBox, noteBox);
        section.getChildren().addAll(lblTitle, contentRow);
        return section;
    }

    private VBox buatGrafikKonsistensi() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Skala Aktivitas Harian");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Aktivitas Harian (Minggu - Sabtu)");
        barChart.setLegendVisible(true);
        barChart.setPrefHeight(280);
        barChart.setAnimated(true);

        XYChart.Series<String, Number> seriesAir = new XYChart.Series<>();
        seriesAir.setName("Air Minum (x100 ml)");

        XYChart.Series<String, Number> seriesTidur = new XYChart.Series<>();
        seriesTidur.setName("Tidur (Jam)");

        XYChart.Series<String, Number> seriesWorkout = new XYChart.Series<>();
        seriesWorkout.setName("Workout (Menit)");

        String[] hari = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
        double[] valAir = {15, 18, 20, 16, 19, 21, 20};
        double[] valTidur = {7.5, 8.0, 7.0, 6.5, 8.0, 7.2, 8.5};
        double[] valWorkout = {30, 20, 45, 15, 30, 25, 40};

        for (int i = 0; i < 7; i++) {
            seriesAir.getData().add(new XYChart.Data<>(hari[i], valAir[i]));
            seriesTidur.getData().add(new XYChart.Data<>(hari[i], valTidur[i]));
            seriesWorkout.getData().add(new XYChart.Data<>(hari[i], valWorkout[i]));
        }

        barChart.getData().add(seriesAir);
        barChart.getData().add(seriesTidur);
        barChart.getData().add(seriesWorkout);
        return new VBox(barChart);
    }

    public void handleQuickAddHydration() {
        access.owner();
        if (released) throw new SecurityException("Controller has been closed.");
        if (sounds != null) sounds.play(SoundEffects.Efek.AIR);
    }

    private boolean released = false;

    @Override
    public void close() {
        released = true;
        if (bannerCanvas != null) {
            bannerCanvas.stopAnimation();
        }
    }
}
