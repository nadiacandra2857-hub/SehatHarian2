package com.sehatharian.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Layanan Data Master Resep Makanan Sehat SehatHarian.
 * Berisi 8 resep otentik lengkap dengan bahan, cara pembuatan, kalori, dan tag sasaran profil.
 */
public class ResepSehatMasterService {

    public record ResepDetail(
        String id,
        String namaKataPertama,
        String namaKataKedua,
        String namaLengkap,
        String fotoPath,
        int kaloriKkal,
        List<String> bahanBahan,
        List<String> caraPembuatan,
        String golonganKesibukan, // "dalam_rumah", "luar_rumah", "semua"
        String golonganUsia       // "dewasa", "lansia", "semua"
    ) {}

    private final List<ResepDetail> daftarResep = new ArrayList<>();

    public ResepSehatMasterService() {
        initResep();
    }

    private void initResep() {
        // 1. BUDDHA BOWL
        daftarResep.add(new ResepDetail(
            "resep-1", "Buddha", "Bowl", "Buddha Bowl",
            "/images/ResepSehat/DatasetMakanan/Buddha_Bowl.png",
            480,
            List.of(
                "1 porsi nasi putih hangat (±150 g)",
                "1 butir telur ayam (rebus lembut)",
                "½ buah alpukat matang, iris memanjang",
                "4 buah tomat ceri, belah dua",
                "30 g keju, potong dadu",
                "1 genggam arugula dan selada keriting",
                "1 sdm tauge kecil & microgreens",
                "1 sdm minyak zaitun extra virgin",
                "1 sdt perasan lemon atau jeruk nipis",
                "Sedikit garam, lada hitam, dan taburan wijen"
            ),
            List.of(
                "Rebus telur selama 8-9 menit sampai matang dengan kuning yang masih lembut. Dinginkan di air es, kupas, lalu belah dua.",
                "Masak nasi seperti biasa, sisihkan hingga bersuhu hangat suam-kuku.",
                "Cuci arugula dan selada keriting, lalu tiriskan sampai benar-benar kering.",
                "Belah tomat ceri jadi dua, iris alpukat tipis membentuk kipas, dan potong keju dadu.",
                "Campur minyak zaitun, perasan lemon, garam, dan lada. Aduk rata sebagai dressing.",
                "Letakkan nasi di satu sisi mangkuk, tata sayuran hijau, telur, alpukat di tengah, tomat, dan keju secara artistik.",
                "Siram dressing tipis-tipis, taburi wijen sangrai dan microgreens sebelum disajikan."
            ),
            "semua", "dewasa"
        ));

        // 2. SALAD PROSCIUTTO
        daftarResep.add(new ResepDetail(
            "resep-2", "Salad", "Prosciutto", "Salad Prosciutto",
            "/images/ResepSehat/DatasetMakanan/Salad_Prosciutto.png",
            410,
            List.of(
                "100 g campuran daun salad (arugula, bayam muda, selada merah)",
                "6 batang asparagus hijau segar",
                "6 buah stroberi segar, belah dua",
                "4 lembar prosciutto (atau smoked beef premium)",
                "50 g keju feta atau ricotta, remukkan",
                "3 sdm kacang polong hijau (green peas)",
                "1 buah jeruk nipis, iris tipis",
                "2 sdm minyak zaitun extra virgin",
                "1 sdm cuka balsamic atau perasan jeruk nipis",
                "1 sdt madu alami, sedikit garam dan lada hitam"
            ),
            List.of(
                "Rebus asparagus 2-3 menit hingga hijau cerah, segera rendam ke air es agar tekstur tetap renyah, lalu tiriskan.",
                "Rebus kacang polong selama 1-2 menit, tiriskan dan dinginkan.",
                "Potong stroberi dan iris tipis jeruk nipis.",
                "Kocok minyak zaitun, cuka balsamic, madu, garam, dan lada hingga tercampur emulsi.",
                "Alasi piring dengan dedaunan salad segar, tata asparagus, stroberi, dan kacang polong.",
                "Sobek prosciutto dan letakkan di beberapa titik, taburi keju remuk dan letakkan irisan jeruk nipis di tengah.",
                "Siram dressing sesaat sebelum dinikmati agar daun tetap renyah dan segar."
            ),
            "luar_rumah", "semua"
        ));

        // 3. GREEK SALAD
        daftarResep.add(new ResepDetail(
            "resep-3", "Greek", "Salad", "Greek Salad",
            "/images/ResepSehat/DatasetMakanan/Greek_Salad.png",
            380,
            List.of(
                "100 g keju feta, potong dadu rapi",
                "1 buah mentimun sedang, potong dadu",
                "6 buah tomat ceri merah dan kuning, belah dua",
                "8 buah buah zaitun hitam kalamata dan hijau",
                "1 genggam selada keriting segar",
                "1 genggam radicchio / selada merah",
                "1 batang romaine / endive, sobek kasar",
                "¼ butir bawang merah, iris tipis",
                "3 sdm minyak zaitun extra virgin",
                "1 sdm cuka anggur merah atau lemon, 1 sdt oregano kering, garam & lada"
            ),
            List.of(
                "Cuci bersih semua daun salad dan sayuran, tiriskan hingga kering sempurna.",
                "Potong mentimun dan keju feta berbentuk dadu rapi, belah tomat ceri.",
                "Kocok minyak zaitun, perasan lemon/cuka, oregano kering, garam, dan lada.",
                "Letakkan selada keriting di dasar mangkuk saji.",
                "Tata daun radicchio, endive, mentimun, tomat ceri, dan buah zaitun di atasnya.",
                "Taruh potongan keju feta di bagian paling atas secara merata.",
                "Siram dressing sesaat sebelum disantap dan beri sedikit taburan oregano aromatik."
            ),
            "dalam_rumah", "lansia"
        ));

        // 4. CHICKEN BOWL
        daftarResep.add(new ResepDetail(
            "resep-4", "Chicken", "Bowl", "Chicken Bowl",
            "/images/ResepSehat/DatasetMakanan/Chicken_Bowl.png",
            550,
            List.of(
                "2 potong dada ayam fillet tanpa kulit (±300 g)",
                "1 buah brokoli sedang (±250 g), potong kuntum",
                "2 porsi nasi putih hangat (±300 g)",
                "2 sdm minyak zaitun",
                "1 sdt madu alami & 1 sdt kecap asin rendah garam",
                "2 siung bawang putih, parut halus",
                "½ sdt paprika bubuk & ½ sdt cabai flakes",
                "Garam dan lada hitam secukupnya"
            ),
            List.of(
                "Belah tipis dada ayam. Lumuri dengan campuran minyak zaitun, madu, kecap asin, bawang putih parut, paprika bubuk, garam, dan lada. Marinasi 15-30 menit.",
                "Panaskan wajan anti-lengket dengan api sedang. Panggang ayam selama 5-6 menit per sisi hingga matang kecokelatan dan juicy.",
                "Istirahatkan ayam selama 5 menit, lalu iris serong setebal ±1 cm.",
                "Rebus brokoli sebentar (1-2 menit), tiriskan lalu tumis cepat dengan sedikit minyak zaitun dan bawang putih cincang hingga harum.",
                "Sajikan nasi di satu sisi mangkuk, brokoli di sisi lainnya, dan potongan dada ayam panggang di atasnya."
            ),
            "luar_rumah", "dewasa"
        ));

        // 5. AVOCADO TOAST
        daftarResep.add(new ResepDetail(
            "resep-5", "Avocado", "Toast", "Avocado Toast",
            "/images/ResepSehat/DatasetMakanan/Avocado_Toast.png",
            360,
            List.of(
                "2 lembar roti gandum utuh (whole grain)",
                "1 butir telur ayam segar (poached egg)",
                "½ buah alpukat mentega matang, iris tipis",
                "80 g snow peas (kacang polong gula muda)",
                "1 batang daun bawang, iris halus",
                "1 sdt minyak zaitun",
                "1 sdt perasan lemon segar",
                "Sedikit cuka putih untuk merebus telur, garam, lada hitam & chili flakes"
            ),
            List.of(
                "Didihkan air dalam panci kecil, beri sedikit cuka putih. Putar air perlahan membentuk pusaran, masukkan telur dan masak 3-4 menit hingga poached egg lembut terbentuk.",
                "Panaskan 1 sdt minyak zaitun, tumis cepat snow peas 2-3 menit dengan api besar hingga renyah manis.",
                "Panggang roti gandum hingga renyah keemasan.",
                "Iris tipis alpukat dan beri sedikit perasan lemon serta garam.",
                "Tata roti di piring, beri tumpukan irisan alpukat, snow peas di samping, dan letakkan poached egg di atas roti.",
                "Taburi daun bawang iris, lada hitam, dan chili flakes. Tusuk kuning telur saat disajikan agar meleleh sempurna."
            ),
            "dalam_rumah", "dewasa"
        ));

        // 6. BREAKFAST HASH
        daftarResep.add(new ResepDetail(
            "resep-6", "Breakfast", "Hash", "Breakfast Hash",
            "/images/ResepSehat/DatasetMakanan/Breakfast_Hash.png",
            450,
            List.of(
                "2 butir telur ayam mata sapi lembut",
                "100 g daging asap (smoked beef berkualitas), potong dadu",
                "3 buah paprika mini (merah & oranye), iris bulat/dadu",
                "½ buah bawang bombay, iris tipis",
                "1 genggam daun kale atau bayam hijau, cincang",
                "1 siung bawang putih, cincang halus",
                "1 sdm minyak zaitun / mentega tawar",
                "Parsley cincang segar, garam, dan lada hitam"
            ),
            List.of(
                "Tumis daging asap dengan sedikit minyak di wajan hingga pinggirannya harum garing, lalu sisihkan.",
                "Di wajan yang sama, tumis bawang bombay dan bawang putih selama 2 menit hingga harum lembut.",
                "Masukkan irisan paprika mini, tumis 3 menit hingga manis layu namun tetap renyah.",
                "Masukkan kembali daging asap, daun kale cincang, garam, dan lada hitam. Aduk 1 menit hingga daun layu.",
                "Pindahkan tumisan hash ke piring saji, buat sedikit ruang di bagian tengah.",
                "Goreng telur mata sapi dengan kuning telur yang masih lembut, letakkan di atas hash.",
                "Taburi daun parsley cincang dan lada hitam segar sebelum dinikmati selagi hangat."
            ),
            "luar_rumah", "lansia"
        ));

        // 7. CHICKEN STIR-FRY
        daftarResep.add(new ResepDetail(
            "resep-7", "Chicken", "Stir-Fry", "Chicken Stir-Fry",
            "/images/ResepSehat/DatasetMakanan/Chicken_Stir-Fry.png",
            520,
            List.of(
                "250 g dada ayam fillet, potong dadu ±2 cm",
                "100 g kubis brussel (brussels sprouts), belah dua",
                "100 g brokoli hijau segar, potong kuntum",
                "80 g buncis muda, potong 4 cm",
                "1 buah wortel manis, iris serong tebal",
                "4 buah kentang baby rebus, iris tebal",
                "2 siung bawang putih, cincang",
                "1½ sdm minyak zaitun extra virgin",
                "1 sdt kecap asin rendah garam, ½ sdt oregano kering, garam & lada"
            ),
            List.of(
                "Lumuri potongan ayam dengan minyak zaitun, kecap asin, oregano, paprika bubuk, garam, dan lada. Diamkan 15 menit.",
                "Rebus singkat kubis brussel, wortel, brokoli, dan buncis 2 menit, lalu rendam di air es agar warnanya tetap hijau segar.",
                "Tumis ayam dengan api sedang-tinggi selama 5-6 menit hingga matang kecokelatan, lalu angkat.",
                "Tumis bawang putih hingga harum, masukkan kubis brussel dan irisan kentang baby, masak hingga permukaan keemasan.",
                "Masukkan semua sayuran rebus dan ayam kembali ke wajan, aduk cepat dengan bumbu selama 2 menit.",
                "Sajikan hangat sebagai hidangan bernutrisi seimbang kaya serat dan protein."
            ),
            "dalam_rumah", "semua"
        ));

        // 8. FRENCH TOAST
        daftarResep.add(new ResepDetail(
            "resep-8", "French", "Toast", "French Toast",
            "/images/ResepSehat/DatasetMakanan/French_Toast.png",
            490,
            List.of(
                "4 lembar roti tawar gandum tebal",
                "2 butir telur ayam",
                "100 ml susu cair rendah lemak",
                "1 sdt ekstrak vanila murni",
                "½ sdt kayu manis bubuk aromatik",
                "1 sdm madu murni atau sirup maple",
                "1 sdm mentega untuk memanggang",
                "Buah pendamping: 4 buah stroberi, 2 sdm blueberry, blackberry, irisan kiwi & nanas",
                "Madu alami untuk siraman & gula halus tipis untuk taburan"
            ),
            List.of(
                "Kocok rata telur, susu cair, vanila, kayu manis bubuk, dan madu di piring lebar.",
                "Celupkan tiap lembar roti tawar selama 15-20 detik per sisi hingga cairan meresap rata.",
                "Lelehkan mentega di wajan anti-lengket dengan api sedang-kecil.",
                "Panggang roti selama 2-3 menit per sisi hingga berwarna cokelat keemasan dan matang lembut di bagian dalam.",
                "Cuci bersih dan potong buah stroberi, kiwi, dan nanas.",
                "Susun tumpukan French toast di piring saji, taburkan aneka buah berry segar di atas dan di sekitarnya.",
                "Siram madu alami atau sirup maple tipis-tipis sesaat sebelum dinikmati."
            ),
            "semua", "dewasa"
        ));
    }

    public List<ResepDetail> getSemuaResep() {
        return List.copyOf(daftarResep);
    }

    public List<ResepDetail> getResepSesuaiProfil(String golonganKesibukan, String golonganUsia) {
        String kesibukan = (golonganKesibukan != null) ? golonganKesibukan.toLowerCase() : "dalam_rumah";
        String usia = (golonganUsia != null) ? golonganUsia.toLowerCase() : "dewasa";

        List<ResepDetail> hasil = daftarResep.stream()
            .filter(r -> ("semua".equalsIgnoreCase(r.golonganKesibukan()) || r.golonganKesibukan().equalsIgnoreCase(kesibukan)) &&
                         ("semua".equalsIgnoreCase(r.golonganUsia()) || r.golonganUsia().equalsIgnoreCase(usia)))
            .toList();

        // Jika hasil filter kurang dari 4, lengkapi dengan resep lainnya agar selalu ada pilihan variatif
        if (hasil.size() < 4) {
            List<ResepDetail> gabungan = new ArrayList<>(hasil);
            for (ResepDetail r : daftarResep) {
                if (!gabungan.contains(r)) {
                    gabungan.add(r);
                }
            }
            return gabungan;
        }
        return hasil;
    }

    public ResepDetail cariResep(String id) {
        return daftarResep.stream()
            .filter(r -> r.id().equalsIgnoreCase(id))
            .findFirst()
            .orElse(daftarResep.get(0));
    }
}
