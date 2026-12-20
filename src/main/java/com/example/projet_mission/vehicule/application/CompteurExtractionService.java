package com.example.projet_mission.vehicule.application;

import org.springframework.stereotype.Service;

import com.example.projet_mission.vehicule.application.command.ExtraireCompteurCommand;
import com.example.projet_mission.vehicule.application.dto.CompteurDataDto;
import com.example.projet_mission.vehicule.domain.model.CompteurData;
import com.example.projet_mission.vehicule.domain.port.CompteurOcrPort;
import com.example.projet_mission.vehicule.domain.port.CompteurParser;

@Service
public class CompteurExtractionService {

    private static final long TAILLE_MAX = 5 * 1024 * 1024; // 5 Mo

    private final CompteurOcrPort ocrPort;
    private final CompteurParser parser;

    public CompteurExtractionService(CompteurOcrPort ocrPort, CompteurParser parser) {
        this.ocrPort = ocrPort;
        this.parser = parser;
    }

    public CompteurDataDto extraire(ExtraireCompteurCommand cmd) {
        valider(cmd);
        String texte = ocrPort.extraireTexte(cmd.image(), cmd.contentType());
        CompteurData data = parser.parse(texte);
        return CompteurDataDto.from(data);
    }

    private void valider(ExtraireCompteurCommand cmd) {
        if (cmd.image() == null) {
            throw new IllegalArgumentException("L'image est obligatoire");
        }
        if (cmd.tailleOctets() > TAILLE_MAX) {
            throw new IllegalArgumentException("L'image dépasse 5 Mo");
        }
        if (cmd.contentType() == null
                || !(cmd.contentType().equals("image/jpeg")
                || cmd.contentType().equals("image/png"))) {
            throw new IllegalArgumentException("JPEG ou PNG uniquement");
        }
    }
}
