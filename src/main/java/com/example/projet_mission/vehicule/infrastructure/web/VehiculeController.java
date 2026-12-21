package com.example.projet_mission.vehicule.infrastructure.web;

import java.net.URI;
import java.util.List;

import com.example.projet_mission.vehicule.application.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.projet_mission.vehicule.application.command.AccidentCommand;
import com.example.projet_mission.vehicule.application.command.DocumentCommand;
import com.example.projet_mission.vehicule.application.command.EntretienCommand;
import com.example.projet_mission.vehicule.application.command.VehiculeCommand;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.infrastructure.web.dto.StatutVehiculeRequest;
import com.example.projet_mission.vehicule.infrastructure.web.dto.VehiculeDetailResponse;
import com.example.projet_mission.vehicule.infrastructure.web.dto.VehiculeResponse;

@RestController
@RequestMapping("/v1/api/vehicules")
public class VehiculeController {

    private final VehiculeService vehiculeService;
    private final VehiculeFinder finder;
    private final DocumentService documentService;
    private final EntretienService entretienService;
    private final AccidentService accidentService;

    public VehiculeController(
            VehiculeService vehiculeService,
            VehiculeFinder finder,
            DocumentService documentService,
            EntretienService entretienService,
            AccidentService accidentService) {
        this.vehiculeService = vehiculeService;
        this.finder = finder;
        this.documentService = documentService;
        this.entretienService = entretienService;
        this.accidentService = accidentService;
    }

    @GetMapping
    public List<VehiculeResponse> lister() {
        return finder.lister().stream()
                .map(VehiculeResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public VehiculeDetailResponse trouver(@PathVariable Long id) {
        return VehiculeDetailResponse.from(finder.trouver(id));
    }

    @PostMapping
    public ResponseEntity<VehiculeDetailResponse> creer(
            @Valid @RequestBody VehiculeCommand cmd) {
        var created = vehiculeService.creer(cmd);
        return ResponseEntity
                .created(URI.create("/v1/api/vehicules/" + created.id()))
                .body(VehiculeDetailResponse.from(created));
    }

    @PutMapping("/{id}")
    public VehiculeDetailResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeCommand cmd) {
        return VehiculeDetailResponse.from(vehiculeService.modifier(id, cmd));
    }

    @PatchMapping("/{id}/statut")
    public VehiculeDetailResponse changerStatut(
            @PathVariable Long id,
            @Valid @RequestBody StatutVehiculeRequest request) {
        return VehiculeDetailResponse.from(
                vehiculeService.changerStatut(id, request.statut()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        vehiculeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // Documents

    @PostMapping("/{id}/documents")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
    public VehiculeDetailResponse ajouterDocument(
            @PathVariable Long id,
            @Valid @RequestBody DocumentCommand cmd) {
        return VehiculeDetailResponse.from(documentService.ajouter(id, cmd));
    }

    @DeleteMapping("/{id}/documents/{docId}")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE')")
    public VehiculeDetailResponse supprimerDocument(
            @PathVariable Long id,
            @PathVariable Long docId) {
        return VehiculeDetailResponse.from(documentService.supprimer(id, docId));
    }

    // Entretiens

    @PostMapping("/{id}/entretiens")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
    public VehiculeDetailResponse ajouterEntretien(
            @PathVariable Long id,
            @Valid @RequestBody EntretienCommand cmd) {
        return VehiculeDetailResponse.from(entretienService.ajouter(id, cmd));
    }

    @DeleteMapping("/{id}/entretiens/{entretienId}")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE')")
    public VehiculeDetailResponse supprimerEntretien(
            @PathVariable Long id,
            @PathVariable Long entretienId) {
        return VehiculeDetailResponse.from(entretienService.supprimer(id, entretienId));
    }

    // Accidents

    @PostMapping("/{id}/accidents")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
    public VehiculeDetailResponse ajouterAccident(
            @PathVariable Long id,
            @Valid @RequestBody AccidentCommand cmd) {
        return VehiculeDetailResponse.from(accidentService.ajouter(id, cmd));
    }

    @DeleteMapping("/{id}/accidents/{accidentId}")
    @PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE')")
    public VehiculeDetailResponse supprimerAccident(
            @PathVariable Long id,
            @PathVariable Long accidentId) {
        return VehiculeDetailResponse.from(accidentService.supprimer(id, accidentId));
    }
}
