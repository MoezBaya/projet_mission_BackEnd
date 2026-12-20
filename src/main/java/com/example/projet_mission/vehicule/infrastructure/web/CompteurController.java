package com.example.projet_mission.vehicule.infrastructure.web;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.projet_mission.vehicule.application.CompteurExtractionService;
import com.example.projet_mission.vehicule.application.command.ExtraireCompteurCommand;
import com.example.projet_mission.vehicule.application.dto.CompteurDataDto;
import com.example.projet_mission.vehicule.infrastructure.web.dto.CompteurExtractionResponse;

@RestController
@RequestMapping("/v1/api/vehicules/compteur")
public class CompteurController {

    private final CompteurExtractionService service;

    public CompteurController(CompteurExtractionService service) {
        this.service = service;
    }

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
    public CompteurExtractionResponse extraire(@RequestParam("image") MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            ExtraireCompteurCommand cmd = new ExtraireCompteurCommand(
                    in, file.getContentType(), file.getSize());
            CompteurDataDto dto = service.extraire(cmd);
            return CompteurExtractionResponse.from(dto);
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire le fichier", e);
        }
    }
}
