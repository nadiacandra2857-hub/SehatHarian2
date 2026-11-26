package com.sehatharian.controller;

import com.sehatharian.model.*;
import com.sehatharian.service.ResepSehatMasterService;
import com.sehatharian.service.ResepSehatMasterService.ResepDetail;
import com.sehatharian.util.FontHelper;
import com.sehatharian.util.AnimationHelper;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.List;
import java.util.Objects;

/**
 * Controller Menu Resep Sehat SehatHarian.
 * Didesain ulang presisi mengacu pada ResepSehat1.png, ResepSehat2.png dan alur PRD.
 */
public final class NutrisiController implements AutoCloseable {

    private final SessionAccess access;
    private final UserSession session;
    private final ResepSehatMasterService resepService = new ResepSehatMasterService();

    @FXML private BorderPane nutritionRoot;
    @FXML private ScrollPane nutritionScroll;
    @FXML private VBox page;
    @FXML private VBox entryActions;

    private StackPane rootOverlay;
    private VBox mainResepView;
    private VBox detailModalOverlay;

    public NutrisiController(UserSession session) {
        this.session = Objects.requireNonNull(session);
        this.access = new SessionAccess(session);
    }

    @FXML
    public void initialize() {
        FontHelper.installFonts();
        bukaHalamanResep();
    }

    public void reload() {
        bukaHalamanResep();
    }

    public void bukaHalamanResep() {
        if (page == null) return;
        page.getChildren().clear();
        page.setStyle("-fx-background-color: #F8FAFC; -fx-font-family: 'Montserrat', sans-serif;");

        rootOverlay = new StackPane();
        rootOverlay.setStyle("-fx-background-color: #F8FAFC;");

        mainResepView = new VBox(24);
        mainResepView.setPadding(new Insets(20, 32, 40, 32));
        mainResepView.setMaxWidth(1160);

        // 1. Banner Makanan Sehat (BannerMakan.png / ResepSehat1.png)
        VBox banner = buatBannerResep();

        // 2. Filter Tag Golongan Pengguna
        HBox filterTagBox = buatFilterTag();

        // 3. Grid 4 Kolom x 2 Baris Resep Sehat
        VBox gridBox = buatGridResep();

        mainResepView.getChildren().addAll(banner, filterTagBox, gridBox);
        rootOverlay.getChildren().add(mainResepView);

        page.getChildren().add(rootOverlay);
    }

    // =========================================================================
    // 1. BANNER RESEP MAKANAN SEHAT
    // =========================================================================
    private VBox buatBannerResep() {
        StackPane bannerStack = new StackPane();
        bannerStack.setPrefHeight(150);
        bannerStack.setMinHeight(140);
        bannerStack.setStyle("-fx-background-color: #162842; -fx-background-radius: 24;");

        try {
            var url = getClass().getResource("/images/ResepSehat/BannerMakan.png");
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

        Label lblTitle = new Label("Makanan Sehat Tidak Boros,");
        lblTitle.setFont(FontHelper.gliker(26));
        lblTitle.setStyle("-fx-text-fill: #9FE833; -fx-font-weight: bold;");

        Label lblSub = new Label("tapi tabungan kesehatan untuk masa depan. MULAILAH DARI SEKARANG!!");
        lblSub.setFont(FontHelper.montserrat(14));
        lblSub.setStyle("-fx-text-fill: #E2E8F0;");
        lblSub.setWrapText(true);

        textBox.getChildren().addAll(lblTitle, lblSub);
        bannerStack.getChildren().add(textBox);

        return new VBox(bannerStack);
    }

    // =========================================================================
    // 2. TAG FILTER PROFIL
    // =========================================================================
    private HBox buatFilterTag() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);

        Pengguna user = session.getActiveUser();
        String kesibukan = (user != null) ? user.getLabelGolonganKesibukan() : "Di Dalam Rumah";
        String usia = (user != null) ? user.getLabelGolonganUsia() : "Dewasa";

        Label lblInfo = new Label("Menampilkan rekomendasi untuk:");
        lblInfo.setFont(FontHelper.montserrat(13));
        lblInfo.setStyle("-fx-text-fill: #64748B;");

        Label tagUsia = new Label(usia);
        tagUsia.setFont(FontHelper.montserratBold(12));
        tagUsia.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #162842; -fx-padding: 4 12; -fx-background-radius: 12;");

        Label tagKesibukan = new Label(kesibukan);
        tagKesibukan.setFont(FontHelper.montserratBold(12));
        tagKesibukan.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #162842; -fx-padding: 4 12; -fx-background-radius: 12;");

        box.getChildren().addAll(lblInfo, tagUsia, tagKesibukan);
        return box;
    }

    // =========================================================================
    // 3. GRID RESEP SEHAT (4 Kolom x 2 Baris)
    // =========================================================================
    private VBox buatGridResep() {
        VBox container = new VBox(16);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        List<ResepDetail> resepList = resepService.getSemuaResep();

        for (int i = 0; i < Math.min(8, resepList.size()); i++) {
            ResepDetail r = resepList.get(i);
            Node card = buatKartuResep(r);
            grid.add(card, i % 4, i / 4);
            GridPane.setHgrow(card, Priority.ALWAYS);
        }

        container.getChildren().add(grid);
        return container;
    }

    private Node buatKartuResep(ResepDetail r) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18, 14, 18, 14));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 10, 0, 0, 4);");

        // Foto Bulat (ResepSehat1.png)
        ImageView photo = new ImageView();
        try {
            var res = getClass().getResource(r.fotoPath());
            if (res != null) {
                photo.setImage(new Image(res.toExternalForm()));
                photo.setFitWidth(100);
                photo.setFitHeight(100);
                photo.setPreserveRatio(true);

                Circle clip = new Circle(50, 50, 50);
                photo.setClip(clip);
            }
        } catch (Exception ignored) {}

        // Nama Menu (Kata pertama hitam, kata kedua coklat terracotta)
        HBox titleGroup = new HBox(4);
        titleGroup.setAlignment(Pos.CENTER);
        Label lblFirst = new Label(r.namaKataPertama());
        lblFirst.setFont(FontHelper.gliker(16));
        lblFirst.setStyle("-fx-text-fill: #162842; -fx-font-weight: bold;");

        Label lblSecond = new Label(r.namaKataKedua());
        lblSecond.setFont(FontHelper.gliker(16));
        lblSecond.setStyle("-fx-text-fill: #A0522D; -fx-font-weight: bold;");

        titleGroup.getChildren().addAll(lblFirst, lblSecond);

        // Kalori Info
        Label lblKalori = new Label(r.kaloriKkal() + " KKAL");
        lblKalori.setFont(FontHelper.montserrat(12));
        lblKalori.setStyle("-fx-text-fill: #64748B;");

        // Tombol Coklat "RESEP" (ResepSehat1.png)
        Button btnResep = new Button("RESEP");
        btnResep.setFont(FontHelper.montserratBold(13));
        btnResep.setMaxWidth(Double.MAX_VALUE);
        btnResep.setPrefHeight(38);
        btnResep.setStyle("-fx-background-color: #A0522D; -fx-text-fill: #FFFFFF; -fx-background-radius: 20; -fx-cursor: hand;");
        btnResep.setOnAction(e -> tampilkanModalDetailResep(r));

        card.getChildren().addAll(photo, titleGroup, lblKalori, btnResep);

        // Hover scale animation
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.02);
            st.setToY(1.02);
            st.play();
        });
        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return card;
    }

    // =========================================================================
    // 4. JENDELA DETAIL RESEP (ResepSehat2.png)
    // Sesuai PRD: Tombol panah kiri di pojok kiri atas untuk menutup, foto menu,
    // kotak hijau "Bahan-bahan" (poin), kotak hijau "Cara Pembuatan" (langkah).
    // =========================================================================
    private void tampilkanModalDetailResep(ResepDetail r) {
        if (detailModalOverlay != null) rootOverlay.getChildren().remove(detailModalOverlay);

        detailModalOverlay = new VBox(20);
        detailModalOverlay.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-padding: 24; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 20, 0, 0, 8);");
        detailModalOverlay.setMaxWidth(860);

        // Tombol Panah Kiri (Back Arrow) + Judul
        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button btnBack = new Button("← Kembali ke Daftar");
        btnBack.setFont(FontHelper.montserratBold(14));
        btnBack.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #162842; -fx-background-radius: 20; -fx-padding: 8 18; -fx-cursor: hand;");
        btnBack.setOnAction(e -> tutupModalDetail());

        Label lblJudul = new Label(r.namaLengkap());
        lblJudul.setFont(FontHelper.gliker(24));
        lblJudul.setStyle("-fx-text-fill: #162842;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblKaloriBadge = new Label("±" + r.kaloriKkal() + " KKAL / Porsi");
        lblKaloriBadge.setFont(FontHelper.montserratBold(13));
        lblKaloriBadge.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #15803D; -fx-padding: 6 14; -fx-background-radius: 12;");

        topBar.getChildren().addAll(btnBack, lblJudul, spacer, lblKaloriBadge);

        // Area Foto Menu
        HBox photoRow = new HBox(20);
        photoRow.setAlignment(Pos.CENTER_LEFT);

        ImageView photo = new ImageView();
        try {
            var res = getClass().getResource(r.fotoPath());
            if (res != null) {
                photo.setImage(new Image(res.toExternalForm()));
                photo.setFitWidth(140);
                photo.setFitHeight(140);
                photo.setClip(new Circle(70, 70, 70));
            }
        } catch (Exception ignored) {}

        VBox quickDesc = new VBox(8);
        quickDesc.setAlignment(Pos.CENTER_LEFT);

        Label tag1 = new Label("Pilihan Menu Bergizi Seimbang");
        tag1.setFont(FontHelper.montserratBold(14));
        tag1.setStyle("-fx-text-fill: #162842;");

        Label tag2 = new Label("Kaya akan serat, protein nabati/hewani, dan vitamin alami untuk menopang energi sepanjang hari.");
        tag2.setFont(FontHelper.montserrat(13));
        tag2.setStyle("-fx-text-fill: #64748B;");
        tag2.setWrapText(true);

        quickDesc.getChildren().addAll(tag1, tag2);
        photoRow.getChildren().addAll(photo, quickDesc);

        // Kotak Hijau: Bahan-Bahan & Cara Pembuatan
        HBox columnsBox = new HBox(20);
        columnsBox.setAlignment(Pos.TOP_LEFT);

        // Kotak Hijau Bahan-Bahan
        VBox bahanBox = new VBox(10);
        bahanBox.setStyle("-fx-background-color: #ECFDF5; -fx-background-radius: 18; -fx-padding: 18;");
        bahanBox.setPrefWidth(380);
        HBox.setHgrow(bahanBox, Priority.ALWAYS);

        Label lblBahan = new Label("BAHAN-BAHAN");
        lblBahan.setFont(FontHelper.gliker(16));
        lblBahan.setStyle("-fx-text-fill: #065F46; -fx-font-weight: bold;");
        bahanBox.getChildren().add(lblBahan);

        for (String b : r.bahanBahan()) {
            Label item = new Label("• " + b);
            item.setFont(FontHelper.montserrat(12));
            item.setStyle("-fx-text-fill: #047857;");
            item.setWrapText(true);
            bahanBox.getChildren().add(item);
        }

        // Kotak Hijau Cara Pembuatan
        VBox langkahBox = new VBox(10);
        langkahBox.setStyle("-fx-background-color: #F0FDF4; -fx-background-radius: 18; -fx-padding: 18;");
        langkahBox.setPrefWidth(420);
        HBox.setHgrow(langkahBox, Priority.ALWAYS);

        Label lblLangkah = new Label("CARA PEMBUATAN");
        lblLangkah.setFont(FontHelper.gliker(16));
        lblLangkah.setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
        langkahBox.getChildren().add(lblLangkah);

        int num = 1;
        for (String c : r.caraPembuatan()) {
            Label item = new Label(num + ". " + c);
            item.setFont(FontHelper.montserrat(12));
            item.setStyle("-fx-text-fill: #15803D;");
            item.setWrapText(true);
            langkahBox.getChildren().add(item);
            num++;
        }

        columnsBox.getChildren().addAll(bahanBox, langkahBox);

        detailModalOverlay.getChildren().addAll(topBar, photoRow, columnsBox);

        // Bungkus dalam ScrollPane agar nyaman dibaca
        ScrollPane modalScroll = new ScrollPane(detailModalOverlay);
        modalScroll.setFitToWidth(true);
        modalScroll.setPrefHeight(560);
        modalScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        StackPane backdrop = new StackPane(modalScroll);
        backdrop.setStyle("-fx-background-color: rgba(15, 23, 42, 0.7);");
        backdrop.setPadding(new Insets(24));

        rootOverlay.getChildren().add(backdrop);
        AnimationHelper.fadeIn(backdrop, 250);
    }

    private void tutupModalDetail() {
        if (rootOverlay.getChildren().size() > 1) {
            rootOverlay.getChildren().remove(rootOverlay.getChildren().size() - 1);
        }
        detailModalOverlay = null;
    }

    @Override
    public void close() {
        tutupModalDetail();
    }
}
