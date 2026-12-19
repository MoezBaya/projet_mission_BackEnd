package com.example.projet_mission.chauffeur.infrastructure.ocr;

import java.io.InputStream;

import org.springframework.stereotype.Component;

import com.example.projet_mission.chauffeur.domain.exception.OcrException;
import com.example.projet_mission.chauffeur.domain.port.PermisOcrPort;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;


@Component
public class TesseractOcrAdapter implements PermisOcrPort {

    private final ITesseract tesseract;

    public TesseractOcrAdapter() {
        this.tesseract = new Tesseract();
        // Langues : français + arabe (selon le permis)
        this.tesseract.setDatapath("src/main/resources/tessdata");
        this.tesseract.setLanguage("fra+ara");
    }

    @Override
    public String extraireTexte(InputStream image, String contentType) {
        try {
            return tesseract.doOCR(imageToFile(image));
        } catch (TesseractException e) {
            throw new OcrException("Échec de l'extraction OCR", e);
        }
    }

    private java.io.File imageToFile(InputStream image) {
        try {
            java.nio.file.Path temp = java.nio.file.Files.createTempFile("permis-", ".img");
            java.nio.file.Files.copy(image, temp,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            temp.toFile().deleteOnExit();
            return temp.toFile();
        } catch (java.io.IOException e) {
            throw new OcrException("Impossible de lire l'image", e);
        }
    }
}
