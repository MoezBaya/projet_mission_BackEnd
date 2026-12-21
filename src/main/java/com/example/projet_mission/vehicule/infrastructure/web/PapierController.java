package com.example.projet_mission.vehicule.infrastructure.web;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.vehicule.application.PapierExtractionService;
import com.example.projet_mission.vehicule.application.dto.PapierExtractionDto;
import com.example.projet_mission.vehicule.domain.model.TypePapier;

@RestController
@RequestMapping("/v1/api/papiers")
public class PapierController {

    private final PapierExtractionService service;

    public PapierController(PapierExtractionService service) {
        this.service = service;
    }

    /** Analyse la photo d'un papier : retourne le fichier conservé et les champs lus. */
    @PostMapping(value = "/analyse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
    public PapierExtractionDto analyser(@RequestParam("type") TypePapier type,
                                        @RequestParam("image") MultipartFile image) {
        try {
            return service.analyser(type, image.getBytes());
        } catch (IOException e) {
            throw new BusinessException("Impossible de lire le fichier");
        }
    }
}
