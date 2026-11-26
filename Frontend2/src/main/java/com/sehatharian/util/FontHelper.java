package com.sehatharian.util;

import javafx.scene.text.Font;
import java.io.InputStream;

/**
 * Utilitas pemuatan font resmi SehatHarian:
 * - Montserrat: Font body & UI utama (Clean, Modern, Accessible).
 * - Gliker (dengan fallback Fredoka): Font display/headline (Rounded Retro Bold).
 */
public final class FontHelper {
    private static boolean installed = false;
    private static Font montserratRegular;
    private static Font montserratMedium;
    private static Font montserratSemiBold;
    private static Font montserratBold;
    private static Font glikerBold;

    private FontHelper() {}

    public static synchronized void installFonts() {
        if (installed) return;
        installed = true;
        try {
            montserratRegular = loadFontResource("/fonts/Montserrat-Regular.ttf", 14);
            montserratMedium = loadFontResource("/fonts/Montserrat-Medium.ttf", 14);
            montserratSemiBold = loadFontResource("/fonts/Montserrat-SemiBold.ttf", 14);
            montserratBold = loadFontResource("/fonts/Montserrat-Bold.ttf", 14);
            loadFontResource("/fonts/Montserrat-ExtraBold.ttf", 14);

            // Gliker Display / Fredoka High Precision Fallback
            glikerBold = loadFontResource("/fonts/Fredoka-Bold.ttf", 20);
            loadFontResource("/fonts/Fredoka-SemiBold.ttf", 18);
            loadFontResource("/fonts/Fredoka-Regular.ttf", 16);
        } catch (Exception e) {
            System.err.println("Peringatan pemuatan font: " + e.getMessage());
        }
    }

    private static Font loadFontResource(String path, double size) {
        try (InputStream is = FontHelper.class.getResourceAsStream(path)) {
            if (is != null) {
                return Font.loadFont(is, size);
            }
        } catch (Exception ignored) {}
        return Font.font("SansSerif", size);
    }

    public static Font montserrat(double size) {
        installFonts();
        return Font.font("Montserrat", size);
    }

    public static Font montserratBold(double size) {
        installFonts();
        return Font.font("Montserrat", javafx.scene.text.FontWeight.BOLD, size);
    }

    public static Font gliker(double size) {
        installFonts();
        // Cek font Gliker di sistem, jika tidak ada gunakan Fredoka/Montserrat
        Font f = Font.font("Gliker", javafx.scene.text.FontWeight.BOLD, size);
        if ("Gliker".equalsIgnoreCase(f.getFamily())) {
            return f;
        }
        Font fredoka = Font.font("Fredoka", javafx.scene.text.FontWeight.BOLD, size);
        if ("Fredoka".equalsIgnoreCase(fredoka.getFamily())) {
            return fredoka;
        }
        return Font.font("Montserrat", javafx.scene.text.FontWeight.EXTRA_BOLD, size);
    }
}
