package com.example.projet_mission.vehicule.infrastructure.ocr;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.exception.OcrException;
import com.example.projet_mission.vehicule.domain.port.CompteurOcrPort;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import net.sourceforge.tess4j.util.LoadLibs;

@Component
public class TesseractCompteurOcrAdapter implements CompteurOcrPort {

    private static final Logger log = LoggerFactory.getLogger(TesseractCompteurOcrAdapter.class);

    private final ITesseract tesseract;

    public TesseractCompteurOcrAdapter() {
        this.tesseract = new Tesseract();

        // Extraire tessdata depuis le classpath
        File tessDataFolder = LoadLibs.extractTessResources("tessdata");
        this.tesseract.setDatapath(tessDataFolder.getAbsolutePath());

        this.tesseract.setLanguage("eng");
        this.tesseract.setPageSegMode(6); // single line of text
        this.tesseract.setVariable("tessedit_char_whitelist", "0123456789. ");
        this.tesseract.setVariable("load_system_dawg", "0");
        this.tesseract.setVariable("load_freq_dawg", "0");
        this.tesseract.setVariable("user_defined_dpi", "300");

        ImageIO.scanForPlugins();
    }

    @Override
    public String extraireTexte(InputStream image, String contentType) {
        try {
            BufferedImage original = ImageIO.read(image);
            if (original == null) {
                throw new OcrException("Format d'image non supporté");
            }

            // Prétraitement
            BufferedImage traitee = pretraiter(original);

            Path temp = Files.createTempFile("compteur-", ".png");
            ImageIO.write(traitee, "PNG", temp.toFile());
            log.info("Image prétraitée sauvegardée : {}", temp.toAbsolutePath());
            temp.toFile().deleteOnExit();

            String texte = tesseract.doOCR(temp.toFile());
            log.info("Texte OCR brut : [{}]", texte);
            return texte;
        } catch (TesseractException | IOException e) {
            throw new OcrException("Échec OCR compteur", e);
        }
    }

    private BufferedImage pretraiter(BufferedImage original) {
        int w = original.getWidth();
        int h = original.getHeight();

        // Recadrer sur le compteur (coordonnées en pourcentage)
        // Ajuste selon ton image (980 x 550)
        int x = (int) (w * 0.38);      // 38% de la largeur
        int y = (int) (h * 0.46);      // 46% de la hauteur
        int largeur = (int) (w * 0.24); // 24% de la largeur
        int hauteur = (int) (h * 0.09); // 9% de la hauteur

        // Vérifier que le recadrage est valide
        if (x + largeur > w) largeur = w - x;
        if (y + hauteur > h) hauteur = h - y;

        BufferedImage recadree = original.getSubimage(x, y, largeur, hauteur);

        // Gris
        BufferedImage gris = new BufferedImage(
                recadree.getWidth(), recadree.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = gris.createGraphics();
        g.drawImage(recadree, 0, 0, null);
        g.dispose();

        // Binarisation
        BufferedImage binaire = binariserOtsu(gris);

        // Inverser si fond sombre
        if (estFondSombre(binaire)) {
            binaire = inverser(binaire);
        }

        return binaire;
    }

    private BufferedImage binariserOtsu(BufferedImage gris) {
        int w = gris.getWidth();
        int h = gris.getHeight();

        // Histogramme
        int[] hist = new int[256];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int v = gris.getRGB(x, y) & 0xFF;
                hist[v]++;
            }
        }

        // Seuil d'Otsu
        long total = (long) w * h;
        long sum = 0;
        for (int i = 0; i < 256; i++) sum += (long) i * hist[i];

        long sumB = 0;
        long wB = 0;
        long max = 0;
        int seuil = 0;
        for (int i = 0; i < 256; i++) {
            wB += hist[i];
            if (wB == 0) continue;
            long wF = total - wB;
            if (wF == 0) break;
            sumB += (long) i * hist[i];
            double mB = (double) sumB / wB;
            double mF = (double) (sum - sumB) / wF;
            double entre = (double) wB * wF * (mB - mF) * (mB - mF);
            if (entre > max) {
                max = (long) entre;
                seuil = i;
            }
        }

        // Appliquer le seuil
        BufferedImage binaire = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_BINARY);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int v = gris.getRGB(x, y) & 0xFF;
                int pixel = v < seuil ? 0x000000 : 0xFFFFFF;
                binaire.setRGB(x, y, pixel);
            }
        }
        return binaire;
    }

    private boolean estFondSombre(BufferedImage binaire) {
        int w = binaire.getWidth();
        int h = binaire.getHeight();
        long noirs = 0;
        long total = (long) w * h;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((binaire.getRGB(x, y) & 0xFF) < 128) noirs++;
            }
        }
        return noirs > total / 2;
    }

    private BufferedImage inverser(BufferedImage binaire) {
        int w = binaire.getWidth();
        int h = binaire.getHeight();
        BufferedImage inv = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_BINARY);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = binaire.getRGB(x, y) & 0xFF;
                inv.setRGB(x, y, rgb < 128 ? 0xFFFFFF : 0x000000);
            }
        }
        return inv;
    }
}

