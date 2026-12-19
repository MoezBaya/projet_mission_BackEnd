package com.example.projet_mission.chauffeur.infrastructure.web;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.projet_mission.chauffeur.application.PermisExtractionService;
import com.example.projet_mission.chauffeur.application.command.ExtrairePermisCommand;
import com.example.projet_mission.chauffeur.application.dto.PermisDataDto;
import com.example.projet_mission.chauffeur.infrastructure.web.dto.PermisExtractionResponse;

@RestController
@RequestMapping("/v1/api/chauffeurs/permis")
public class PermisController {

    private final PermisExtractionService service;

    public PermisController(PermisExtractionService service) {
        this.service = service;
    }

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PermisExtractionResponse extraire(@RequestParam("image") MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            ExtrairePermisCommand cmd = new ExtrairePermisCommand(
                    in, file.getContentType(), file.getSize());
            PermisDataDto dto = service.extraire(cmd);
            return PermisExtractionResponse.from(dto);
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire le fichier", e);
        }
    }
}
