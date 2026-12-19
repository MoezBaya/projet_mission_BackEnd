package com.example.projet_mission.chauffeur.application;

import com.example.projet_mission.chauffeur.domain.port.PermisParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.chauffeur.application.command.ExtrairePermisCommand;
import com.example.projet_mission.chauffeur.application.dto.PermisDataDto;
import com.example.projet_mission.chauffeur.domain.model.PermisData;
import com.example.projet_mission.chauffeur.domain.port.PermisOcrPort;


@Service
@Transactional(readOnly = true)
public class PermisExtractionService {

    private static final long TAILLE_MAX = 5 * 1024 * 1024; // 5 Mo

    private final PermisOcrPort ocrPort;
    private final PermisParser parser;

    public PermisExtractionService(PermisOcrPort ocrPort, PermisParser parser) {
        this.ocrPort = ocrPort;
        this.parser = parser;
    }

    public PermisDataDto extraire(ExtrairePermisCommand cmd) {
        valider(cmd);

        String texte = ocrPort.extraireTexte(cmd.image(), cmd.contentType());
        PermisData data = parser.parse(texte);

        return PermisDataDto.from(data);
    }

    private void valider(ExtrairePermisCommand cmd) {
        if (cmd.image() == null) {
            throw new IllegalArgumentException("L'image est obligatoire");
        }
        if (cmd.tailleOctets() > TAILLE_MAX) {
            throw new IllegalArgumentException("L'image dépasse la taille maximale (5 Mo)");
        }
        if (cmd.contentType() == null
                || !(cmd.contentType().equals("image/jpeg")
                || cmd.contentType().equals("image/png"))) {
            throw new IllegalArgumentException(
                    "Type de fichier non supporté (JPEG ou PNG uniquement)");
        }
    }
}
