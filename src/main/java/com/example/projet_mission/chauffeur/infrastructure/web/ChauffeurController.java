package com.example.projet_mission.chauffeur.infrastructure.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.projet_mission.chauffeur.application.ChauffeurService;
import com.example.projet_mission.chauffeur.application.command.ChauffeurCommand;
import com.example.projet_mission.chauffeur.application.dto.ChauffeurDto;
import com.example.projet_mission.chauffeur.infrastructure.web.dto.ChauffeurResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/api/chauffeurs")
public class ChauffeurController {

    private final ChauffeurService service;

    public ChauffeurController(ChauffeurService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
    public Page<ChauffeurResponse> lister(Pageable pageable) {
        return service.lister(pageable).map(ChauffeurResponse::from);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
    public ChauffeurResponse trouver(@PathVariable Long id) {
        return ChauffeurResponse.from(service.trouver(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('DIRECTEUR')")
    public ResponseEntity<ChauffeurResponse> creer(
            @Valid @RequestBody ChauffeurCommand cmd) {
        ChauffeurDto dto = service.creer(cmd);
        return ResponseEntity.status(201).body(ChauffeurResponse.from(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTEUR')")
    public ChauffeurResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody ChauffeurCommand cmd) {
        return ChauffeurResponse.from(service.modifier(id, cmd));
    }

    @PatchMapping("/{id}/disponible")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE')")
    public ChauffeurResponse marquerDisponible(@PathVariable Long id) {
        return ChauffeurResponse.from(service.marquerDisponible(id));
    }

    @PatchMapping("/{id}/indisponible")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE')")
    public ChauffeurResponse marquerIndisponible(@PathVariable Long id) {
        return ChauffeurResponse.from(service.marquerIndisponible(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTEUR')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}