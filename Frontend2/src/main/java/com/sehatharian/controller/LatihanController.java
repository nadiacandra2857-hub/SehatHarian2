package com.sehatharian.controller;

import com.sehatharian.catalog.Exercise;
import com.sehatharian.model.Pengguna;
import com.sehatharian.model.SessionAccess;
import com.sehatharian.model.UserSession;
import com.sehatharian.service.WorkoutMasterService;
import com.sehatharian.service.WorkoutMasterService.GerakanWorkout;
import com.sehatharian.util.FontHelper;
import com.sehatharian.util.IconFactory;
import com.sehatharian.util.SoundEffects;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Controller Layanan Workout SehatHarian.
 * Didesain ulang presisi mengacu pada Workout1.png, Workout2.png dan PRD.
 */
public final class LatihanController implements AutoCloseable {
    private final UserSession session;
    private final WorkoutMasterService workoutService = new WorkoutMasterService();

    @FXML private ScrollPane latihanRoot;

    private StackPane rootLayer;
    private VBox mainContentBox;
    private String kategoriAktif = "dalam_rumah";
    private String kategoriRekomendasi = "dalam_rumah";

    // Video Player Modal State
    private StackPane videoModalOverlay;
    private Timeline countdownTimeline;
    private int sisaDetik = 45;
    private boolean isPaused = false;
    private GerakanWorkout gerakanSedangAktif;
    private MediaPlayer mediaPlayer;
    private Label lblTimer;
    private Label lblStatusSelesai;
    private Button btnKembali;
    private Button btnPausePlay;

    private Consumer<Exercise> manualSelection;

    public LatihanController(UserSession session) {
        this.session = Objects.requireNonNull(session);
    }

    @FXML
    public void initialize() {
        FontHelper.installFonts();
        bukaHalamanWorkout();
    }

    public void setManualSelection(Consumer<Exercise> action) {
        this.manualSelection = action;
    }

    public void open() {
        bukaHalamanWorkout();
    }

    public void requestLeave(Runnable leave) {
        // Jika sedang memutar video dan belum selesai, izinkan konfirmasi
        if (videoModalOverlay != null && sisaDetik > 0) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Latihan sedang berjalan. Yakin ingin meninggalkan halaman?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait().ifPresent(res -> {
                if (res == ButtonType.YES) {
                    tutupVideoModal();
                    if (leave != null) leave.run();
                }
            });
            return;
        }
        if (leave != null) leave.run();
    }

    public void bukaHalamanWorkout() {
        Pengguna user = session.getActiveUser();
        String kesibukan = (user != null) ? user.getGolonganKesibukan() : "dalam_rumah";
        String usia = (user != null) ? user.getGolonganUsia() : "dewasa";
        kategoriRekomendasi = workoutService.tentukanKategoriRekomendasi(usia, kesibukan);
        kategoriAktif = kategoriRekomendasi;

        rootLayer = new StackPane();
        rootLayer.setStyle("-fx-background-color: #F8FAFC; -fx-font-family: 'Montserrat', sans-serif;");

        mainContentBox = new VBox(24);
        mainContentBox.setPadding(new Insets(20, 32, 40, 32));
        mainContentBox.setMaxWidth(1160);

        // 1. Header Banner Workout (Workout1.png)
        VBox banner = buatBannerWorkout();

        // 2. Tiga Tab / Shape Kategori
        HBox tabsKategori = buatTabsKategori();

        // 3. Grid Gerakan Workout (4 kolom x 2 baris)
        VBox gridContainer = buatGridGerakan();

        mainContentBox.getChildren().addAll(banner, tabsKategori, gridContainer);

        rootLayer.getChildren().add(mainContentBox);
        latihanRoot.setContent(rootLayer);
    }

    // =========================================================================
    // 1. BANNER WORKOUT
    // =========================================================================
    private VBox buatBannerWorkout() {
        StackPane bannerStack = new StackPane();
        bannerStack.setPrefHeight(150);
        bannerStack.setMinHeight(140);
        bannerStack.setStyle("-fx-background-color: #162842; -fx-background-radius: 24;");

        // Background Image atau BannerWorkout.png
        try {
            var url = getClass().getResource("/images/Workout/BannerWorkout.png");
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

        Label lblTitle = new Label("Senggang Jadi Sehat, Bukan Sekadar Santai.");
        lblTitle.setFont(FontHelper.gliker(26));
        lblTitle.setStyle("-fx-text-fill: #9FE833; -fx-font-weight: bold;");

        Label lblSub = new Label("Lima belas menit olahraga hari ini lebih berharga daripada niat sebulan yang tak pernah dimulai.");
        lblSub.setFont(FontHelper.montserrat(14));
        lblSub.setStyle("-fx-text-fill: #E2E8F0;");
        lblSub.setWrapText(true);

        textBox.getChildren().addAll(lblTitle, lblSub);
        bannerStack.getChildren().add(textBox);

        return new VBox(bannerStack);
    }

    // =========================================================================
    // 2. KARTU KATEGORI / TABS (Didalam Rumah, Diluar Rumah, Khusus Lansia)
    // =========================================================================
    private HBox buatTabsKategori() {
        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER);

        Node tab1 = buatTabItem("Didalam Rumah", "dalam_rumah", "/images/Workout/shape1.png");
        Node tab2 = buatTabItem("Diluar Rumah", "luar_rumah", "/images/Workout/shape2.png");
        Node tab3 = buatTabItem("Khusus Lansia", "khusus_lansia", "/images/Workout/shape3.png");

        HBox.setHgrow(tab1, Priority.ALWAYS);
        HBox.setHgrow(tab2, Priority.ALWAYS);
        HBox.setHgrow(tab3, Priority.ALWAYS);

        row.getChildren().addAll(tab1, tab2, tab3);
        return row;
    }

    private Node buatTabItem(String judul, String categoryKey, String shapeImgPath) {
        StackPane card = new StackPane();
        boolean isActive = kategoriAktif.equalsIgnoreCase(categoryKey);
        boolean isRecommended = kategoriRekomendasi.equalsIgnoreCase(categoryKey);

        card.setMinHeight(90);
        card.setPrefHeight(100);
        String borderStyle = isActive ? "-fx-border-color: #9FE833; -fx-border-width: 3; -fx-border-radius: 20;" : "-fx-border-color: transparent;";
        card.setStyle("-fx-background-color: #162842; -fx-background-radius: 20; -fx-cursor: hand; " + borderStyle);

        // Gambar shape latar belakang
        try {
            var url = getClass().getResource(shapeImgPath);
            if (url != null) {
                ImageView shapeView = new ImageView(new Image(url.toExternalForm()));
                shapeView.setFitHeight(95);
                shapeView.setPreserveRatio(true);
                shapeView.setOpacity(0.4);
                StackPane.setAlignment(shapeView, Pos.CENTER_RIGHT);
                card.getChildren().add(shapeView);
            }
        } catch (Exception ignored) {}

        VBox content = new VBox(4);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(16, 24, 16, 24));

        Label lbl = new Label("WORKOUT\n" + judul.toUpperCase());
        lbl.setFont(FontHelper.gliker(16));
        lbl.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold;");

        content.getChildren().add(lbl);

        if (isRecommended) {
            Label badge = new Label("★ Rekomendasi untukmu");
            badge.setFont(FontHelper.montserratBold(11));
            badge.setStyle("-fx-background-color: #9FE833; -fx-text-fill: #162842; -fx-padding: 2 8; -fx-background-radius: 10;");
            content.getChildren().add(badge);
        }

        card.getChildren().add(content);

        card.setOnMouseClicked(e -> {
            kategoriAktif = categoryKey;
            bukaHalamanWorkout();
        });

        return card;
    }

    // =========================================================================
    // 3. GRID DAFTAR GERAKAN (4 kolom x 2 baris)
    // =========================================================================
    private VBox buatGridGerakan() {
        VBox container = new VBox(16);

        Label lblSection = new Label("Gerakan Tersedia (" + dapatkanLabelKategori(kategoriAktif) + ")");
        lblSection.setFont(FontHelper.gliker(20));
        lblSection.setStyle("-fx-text-fill: #162842;");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        List<GerakanWorkout> gerakanList = workoutService.getGerakanByKategori(kategoriAktif);

        for (int i = 0; i < Math.min(8, gerakanList.size()); i++) {
            GerakanWorkout g = gerakanList.get(i);
            Node card = buatKartuGerakan(g);
            grid.add(card, i % 4, i / 4);
            GridPane.setHgrow(card, Priority.ALWAYS);
        }

        container.getChildren().addAll(lblSection, grid);
        return container;
    }

    private Node buatKartuGerakan(GerakanWorkout g) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 10, 0, 0, 4);");

        // Thumbnail
        ImageView thumb = new ImageView();
        try {
            var url = getClass().getResource(g.thumbnailPath());
            if (url != null) {
                thumb.setImage(new Image(url.toExternalForm()));
                thumb.setFitHeight(130);
                thumb.setFitWidth(220);
                thumb.setPreserveRatio(false);

                Rectangle clip = new Rectangle(0, 0, 220, 130);
                clip.setArcWidth(16);
                clip.setArcHeight(16);
                thumb.setClip(clip);
            }
        } catch (Exception ignored) {}

        // Nama Gerakan
        Label lblNama = new Label(g.nama());
        lblNama.setFont(FontHelper.gliker(16));
        lblNama.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");
        lblNama.setAlignment(Pos.CENTER);

        // Durasi Badge
        Label lblDurasi = new Label(g.formatDurasi());
        lblDurasi.setFont(FontHelper.montserrat(12));
        lblDurasi.setStyle("-fx-text-fill: #64748B;");

        // Tombol Shape Putih / Hijau "Mulai" (Workout1.png)
        Button btnMulai = new Button("Mulai");
        btnMulai.setFont(FontHelper.montserratBold(13));
        btnMulai.setMaxWidth(Double.MAX_VALUE);
        btnMulai.setPrefHeight(38);
        btnMulai.setStyle("-fx-background-color: #9FE833; -fx-text-fill: #162842; -fx-background-radius: 20; -fx-cursor: hand;");
        btnMulai.setOnAction(e -> mulaiLatihanVideo(g));

        card.getChildren().addAll(thumb, lblNama, lblDurasi, btnMulai);
        return card;
    }

    // =========================================================================
    // 4. MODAL POP-UP VIDEO LATIHAN (Workout2.png)
    // Sesuai PRD: Otomatis berjalan, hitung mundur mm:ss, tidak dapat ditutup
    // sebelum waktu habis, ada pause/play dan prev/next, setelah selesai muncul tombol kembali.
    // =========================================================================
    private void mulaiLatihanVideo(GerakanWorkout gerakan) {
        this.gerakanSedangAktif = gerakan;
        this.sisaDetik = gerakan.durasiDetik();
        this.isPaused = false;

        videoModalOverlay = new StackPane();
        videoModalOverlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.88);");

        VBox playerBox = new VBox(18);
        playerBox.setAlignment(Pos.CENTER);
        playerBox.setMaxWidth(720);
        playerBox.setPadding(new Insets(24));
        playerBox.setStyle("-fx-background-color: #162842; -fx-background-radius: 24; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 20, 0, 0, 10);");

        // Judul Gerakan
        Label lblJudulModal = new Label(gerakan.nama());
        lblJudulModal.setFont(FontHelper.gliker(26));
        lblJudulModal.setStyle("-fx-text-fill: #9FE833;");

        // Area Pemutar Video / Ilustrasi Video
        StackPane videoFrame = new StackPane();
        videoFrame.setPrefSize(640, 360);
        videoFrame.setStyle("-fx-background-color: #000000; -fx-background-radius: 16;");

        MediaView mediaView = inisialisasiMediaView(gerakan.videoPath());
        if (mediaView != null) {
            mediaView.setFitWidth(640);
            mediaView.setFitHeight(360);
            videoFrame.getChildren().add(mediaView);
        } else {
            // Fallback animasi jika platform media belum memuat codec
            try {
                var url = getClass().getResource(gerakan.thumbnailPath());
                if (url != null) {
                    ImageView staticView = new ImageView(new Image(url.toExternalForm()));
                    staticView.setFitWidth(640);
                    staticView.setFitHeight(360);
                    videoFrame.getChildren().add(staticView);
                }
            } catch (Exception ignored) {}
        }

        // Timer Hitung Mundur (Format mm : ss)
        lblTimer = new Label(formatTimer(sisaDetik));
        lblTimer.setFont(FontHelper.gliker(38));
        lblTimer.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold;");

        // Status Selesai Label (tersembunyi sampai selesai)
        lblStatusSelesai = new Label("Latihan Selesai! Kerja Luar Biasa! \u2713");
        lblStatusSelesai.setFont(FontHelper.montserratBold(16));
        lblStatusSelesai.setStyle("-fx-text-fill: #9FE833;");
        lblStatusSelesai.setVisible(false);
        lblStatusSelesai.setManaged(false);

        // Kontrol: Prev, Pause/Play, Next
        HBox controls = new HBox(20);
        controls.setAlignment(Pos.CENTER);

        Button btnPrev = new Button("<<");
        btnPrev.setFont(FontHelper.montserratBold(16));
        btnPrev.setStyle("-fx-background-color: #334155; -fx-text-fill: #FFFFFF; -fx-background-radius: 20; -fx-cursor: hand; -fx-min-width: 50;");
        btnPrev.setOnAction(e -> gantiGerakan(-1));

        btnPausePlay = new Button("||");
        btnPausePlay.setFont(FontHelper.montserratBold(18));
        btnPausePlay.setStyle("-fx-background-color: #9FE833; -fx-text-fill: #162842; -fx-background-radius: 25; -fx-cursor: hand; -fx-min-width: 60; -fx-min-height: 45;");
        btnPausePlay.setOnAction(e -> togglePause());

        Button btnNext = new Button(">>");
        btnNext.setFont(FontHelper.montserratBold(16));
        btnNext.setStyle("-fx-background-color: #334155; -fx-text-fill: #FFFFFF; -fx-background-radius: 20; -fx-cursor: hand; -fx-min-width: 50;");
        btnNext.setOnAction(e -> gantiGerakan(1));

        controls.getChildren().addAll(btnPrev, btnPausePlay, btnNext);

        // Tombol Kembali (Hanya aktif setelah timer selesai)
        btnKembali = new Button("Kembali ke Daftar Gerakan");
        btnKembali.setFont(FontHelper.montserratBold(14));
        btnKembali.setStyle("-fx-background-color: #9FE833; -fx-text-fill: #162842; -fx-background-radius: 20; -fx-cursor: hand; -fx-padding: 10 24;");
        btnKembali.setVisible(false);
        btnKembali.setManaged(false);
        btnKembali.setOnAction(e -> tutupVideoModal());

        playerBox.getChildren().addAll(lblJudulModal, videoFrame, lblTimer, lblStatusSelesai, controls, btnKembali);
        videoModalOverlay.getChildren().add(playerBox);

        rootLayer.getChildren().add(videoModalOverlay);

        // Jalankan Timer Otomatis
        jalankanTimer();
    }

    private MediaView inisialisasiMediaView(String videoPath) {
        try {
            URL resource = getClass().getResource(videoPath);
            if (resource != null) {
                Media media = new Media(resource.toExternalForm());
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayer.setAutoPlay(true);
                return new MediaView(mediaPlayer);
            }
        } catch (Throwable ignored) {
            // JavaFX media fallback jika driver platform tidak mendukung
        }
        return null;
    }

    private void jalankanTimer() {
        if (countdownTimeline != null) countdownTimeline.stop();
        countdownTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (!isPaused && sisaDetik > 0) {
                sisaDetik--;
                lblTimer.setText(formatTimer(sisaDetik));
                if (sisaDetik == 0) {
                    padaLatihanSelesai();
                }
            }
        }));
        countdownTimeline.setCycleCount(Timeline.INDEFINITE);
        countdownTimeline.play();
    }

    private void togglePause() {
        isPaused = !isPaused;
        btnPausePlay.setText(isPaused ? "▶" : "||");
        if (mediaPlayer != null) {
            if (isPaused) mediaPlayer.pause();
            else mediaPlayer.play();
        }
    }

    private void gantiGerakan(int offset) {
        List<GerakanWorkout> list = workoutService.getGerakanByKategori(kategoriAktif);
        int idx = list.indexOf(gerakanSedangAktif);
        if (idx == -1) idx = 0;
        int nextIdx = (idx + offset + list.size()) % list.size();
        tutupVideoModal();
        mulaiLatihanVideo(list.get(nextIdx));
    }

    private void padaLatihanSelesai() {
        if (countdownTimeline != null) countdownTimeline.stop();
        if (mediaPlayer != null) mediaPlayer.stop();
        lblStatusSelesai.setVisible(true);
        lblStatusSelesai.setManaged(true);
        btnKembali.setVisible(true);
        btnKembali.setManaged(true);
        btnPausePlay.setDisable(true);
    }

    private void tutupVideoModal() {
        if (countdownTimeline != null) {
            countdownTimeline.stop();
            countdownTimeline = null;
        }
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        if (videoModalOverlay != null) {
            rootLayer.getChildren().remove(videoModalOverlay);
            videoModalOverlay = null;
        }
    }

    private String formatTimer(int detik) {
        int m = detik / 60;
        int s = detik % 60;
        return String.format("%02d : %02d", m, s);
    }

    private String dapatkanLabelKategori(String key) {
        if ("dalam_rumah".equalsIgnoreCase(key)) return "Didalam Rumah";
        if ("luar_rumah".equalsIgnoreCase(key)) return "Diluar Rumah";
        return "Khusus Lansia";
    }

    @Override
    public void close() {
        tutupVideoModal();
    }
}
