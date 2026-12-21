package com.example.projet_mission.vehicule.infrastructure.ocr;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.exception.OcrException;
import com.example.projet_mission.vehicule.domain.port.PapierOcrPort;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import net.sourceforge.tess4j.util.LoadLibs;

/**
 * Lecture de papiers entiers (cartes, attestations, factures, constats).
 * Contrairement au compteur, l'image n'est pas recadrée : on la met à l'échelle
 * et on étire le contraste, puis Tesseract lit toute la page.
 */
@Component
public class TesseractPapierOcrAdapter implements PapierOcrPort {

    private static final int LARGEUR_MIN = 1600;
    private static final int LARGEUR_MAX = 3000;

    private final String langues;
    private volatile File dossierDonnees;

    public TesseractPapierOcrAdapter(@Value("${ocr.papier.langues:fra+eng}") String langues) {
        this.langues = langues;
        ImageIO.scanForPlugins();
    }

    @Override
    public String extraireTexte(byte[] image) {
        try {
            BufferedImage original = ImageIO.read(new ByteArrayInputStream(image));
            if (original == null) {
                throw new OcrException("Format d'image non supporté");
            }
            // Une instance par appel : Tesseract n'est pas thread-safe.
            Tesseract tesseract = new Tesseract();
            tesseract.setDatapath(dossierDonnees().getAbsolutePath());
            tesseract.setLanguage(langues);
            tesseract.setPageSegMode(3);
            tesseract.setVariable("user_defined_dpi", "300");
            return tesseract.doOCR(preparer(original));
        } catch (TesseractException | IOException e) {
            throw new OcrException("Échec de la lecture du papier", e);
        }
    }

    private File dossierDonnees() {
        File d = dossierDonnees;
        if (d == null) {
            synchronized (this) {
                if (dossierDonnees == null) {
                    dossierDonnees = LoadLibs.extractTessResources("tessdata");
                }
                d = dossierDonnees;
            }
        }
        return d;
    }

    private BufferedImage preparer(BufferedImage original) {
        int largeur = original.getWidth();
        int hauteur = original.getHeight();
        double echelle = 1.0;
        if (largeur < LARGEUR_MIN) echelle = (double) LARGEUR_MIN / largeur;
        if (largeur > LARGEUR_MAX) echelle = (double) LARGEUR_MAX / largeur;

        int w = Math.max(1, (int) Math.round(largeur * echelle));
        int h = Math.max(1, (int) Math.round(hauteur * echelle));

        BufferedImage gris = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = gris.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(original, 0, 0, w, h, null);
        g.dispose();

        return etirerContraste(gris);
    }

    /** Étire l'histogramme entre les percentiles 1 % et 99 % pour effacer les fonds gris ou ombrés. */
    private BufferedImage etirerContraste(BufferedImage gris) {
        int w = gris.getWidth();
        int h = gris.getHeight();
        int[] histogramme = new int[256];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                histogramme[gris.getRaster().getSample(x, y, 0)]++;
            }
        }
        long total = (long) w * h;
        int bas = 0;
        int haut = 255;
        long cumul = 0;
        for (int i = 0; i < 256; i++) {
            cumul += histogramme[i];
            if (cumul >= total * 0.01) { bas = i; break; }
        }
        cumul = 0;
        for (int i = 255; i >= 0; i--) {
            cumul += histogramme[i];
            if (cumul >= total * 0.01) { haut = i; break; }
        }
        if (haut - bas < 20) {
            return gris;
        }
        float facteur = 255f / (haut - bas);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int v = gris.getRaster().getSample(x, y, 0);
                int n = Math.round((v - bas) * facteur);
                gris.getRaster().setSample(x, y, 0, Math.max(0, Math.min(255, n)));
            }
        }
        return gris;
    }
}
