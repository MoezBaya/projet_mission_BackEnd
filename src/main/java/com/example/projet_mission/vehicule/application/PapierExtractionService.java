package com.example.projet_mission.vehicule.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.storage.FichierStockage;
import com.example.projet_mission.shared.storage.TypeFichier;
import com.example.projet_mission.vehicule.application.dto.PapierExtractionDto;
import com.example.projet_mission.vehicule.domain.model.PapierData;
import com.example.projet_mission.vehicule.domain.model.TypePapier;
import com.example.projet_mission.vehicule.domain.port.PapierOcrPort;
import com.example.projet_mission.vehicule.domain.port.PapierParser;

/**
 * Range la photo d'un papier puis en extrait les informations importantes
 * (dates, numéros, montants...). Si la lecture échoue, la photo est quand même
 * conservée et l'utilisateur saisit les champs à la main : l'ajout n'est jamais bloqué.
 */
@Service
public class PapierExtractionService {

    private static final Logger log = LoggerFactory.getLogger(PapierExtractionService.class);
    private static final long TAILLE_MAX = 5L * 1024 * 1024;

    private final FichierStockage stockage;
    private final PapierOcrPort ocr;
    private final PapierParser parser;

    public PapierExtractionService(FichierStockage stockage, PapierOcrPort ocr, PapierParser parser) {
        this.stockage = stockage;
        this.ocr = ocr;
        this.parser = parser;
    }

    public PapierExtractionDto analyser(TypePapier type, byte[] contenu) {
        if (type == null) {
            throw new BusinessException("Le type de papier est obligatoire");
        }
        if (contenu == null || contenu.length == 0) {
            throw new BusinessException("L'image est obligatoire");
        }
        if (contenu.length > TAILLE_MAX) {
            throw new BusinessException("L'image dépasse 5 Mo");
        }
        TypeFichier format = TypeFichier.detecter(contenu);
        if (format == null || !format.estImage()) {
            throw new BusinessException("JPEG ou PNG uniquement");
        }

        String fichier = stockage.enregistrer(contenu, format);

        PapierData donnees = PapierData.vide();
        boolean lecture = true;
        try {
            donnees = parser.parse(type, ocr.extraireTexte(contenu));
        } catch (RuntimeException | LinkageError e) {
            lecture = false;
            log.warn("Lecture automatique impossible pour {} : {}", type, e.toString());
        }

        double confiance = donnees.confiance(type);
        return new PapierExtractionDto(
                fichier,
                type.name(),
                donnees,
                donnees.champsTrouves(),
                confiance,
                lecture,
                message(lecture, confiance));
    }

    private static String message(boolean lecture, double confiance) {
        if (!lecture) {
            return "La lecture automatique est indisponible : la photo est enregistrée, saisissez les informations.";
        }
        if (confiance == 0.0) {
            return "Aucune information lisible : la photo est enregistrée, saisissez les informations.";
        }
        if (confiance < 1.0) {
            return "Extraction partielle : vérifiez les champs remplis et complétez les autres.";
        }
        return "Extraction réussie : vérifiez les valeurs avant d'enregistrer.";
    }
}
