package com.example.projet_mission.vehicule.infrastructure.ocr;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.exception.OcrException;
import com.example.projet_mission.vehicule.domain.port.CompteurOcrPort;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import net.sourceforge.tess4j.util.LoadLibs;

@Component
public class TesseractCompteurOcrAdapter implements CompteurOcrPort {

    private final ITesseract tesseract;

    public TesseractCompteurOcrAdapter() {
        this.tesseract = new Tesseract();

        // ⚠️ Extraire tessdata depuis le classpath
        File tessDataFolder = LoadLibs.extractTessResources("tessdata");
        this.tesseract.setDatapath(tessDataFolder.getAbsolutePath());

        this.tesseract.setLanguage("eng");
        this.tesseract.setPageSegMode(7);
        this.tesseract.setVariable("tessedit_char_whitelist", "0123456789. ");

        // Scanner les plugins JAI
        ImageIO.scanForPlugins();
    }

    @Override
    public String extraireTexte(InputStream image, String contentType) {
        try {
            var buffered = ImageIO.read(image);
            if (buffered == null) {
                throw new OcrException("Format d'image non supporté");
            }

            Path temp = Files.createTempFile("compteur-", ".png");
            ImageIO.write(buffered, "PNG", temp.toFile());
            temp.toFile().deleteOnExit();

            return tesseract.doOCR(temp.toFile());
        } catch (TesseractException | IOException e) {
            throw new OcrException("Échec OCR compteur", e);
        }
    }
}

