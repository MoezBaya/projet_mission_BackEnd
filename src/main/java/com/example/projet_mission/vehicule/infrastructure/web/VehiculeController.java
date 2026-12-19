package com.example.projet_mission.vehicule.infrastructure.web;

import java.util.List;

import com.sun.net.httpserver.Headers;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.projet_mission.vehicule.application.VehiculeService;
import com.example.projet_mission.vehicule.application.command.DocumentCommand;
import com.example.projet_mission.vehicule.application.command.VehiculeCommand;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.infrastructure.web.dto.VehiculeDetailResponse;
import com.example.projet_mission.vehicule.infrastructure.web.dto.VehiculeResponse;

@RestController
@RequestMapping("/v1/api/vehicules")
public class VehiculeController {

    private final VehiculeService service;

    public VehiculeController(VehiculeService service) {
        this.service = service;
    }

    @GetMapping
    public List<VehiculeResponse> lister() {
        return service.lister()
                .stream()
                .map(VehiculeResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public VehiculeDetailResponse trouver(@PathVariable Long id) {
        return VehiculeDetailResponse.from(service.trouver(id));
    }

    @PostMapping
    public ResponseEntity<VehiculeDetailResponse> creer(@RequestBody VehiculeCommand cmd) {
        var created = service.creer(cmd);
        return ResponseEntity.status(201).body(VehiculeDetailResponse.from(created));
    }

    @PutMapping("/{id}")
    public VehiculeDetailResponse modifier(@PathVariable Long id,
                                           @RequestBody VehiculeCommand cmd) {
        return VehiculeDetailResponse.from(service.modifier(id, cmd));
    }

    @PatchMapping("/{id}/statut")
    public VehiculeDetailResponse changerStatut(@PathVariable Long id,
                                                @RequestBody StatutVehicule statut) {
        return VehiculeDetailResponse.from(service.changerStatut(id, statut));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/documents")
    public VehiculeDetailResponse ajouterDocument(@PathVariable Long id,
                                                  @RequestBody DocumentCommand cmd) {
        DocumentCommand withId = new DocumentCommand(
                id, cmd.type(), cmd.numero(), cmd.dateEmission(),
                cmd.dateExpiration(), cmd.fichier());
        return VehiculeDetailResponse.from(service.ajouterDocument(withId));
    }

    @DeleteMapping("/{id}/documents/{docId}")
    @PreAuthorize("hasRole('DIRECTUER')")
    public VehiculeDetailResponse supprimerDocument(@PathVariable Long id,
                                                    @PathVariable Long docId) {
        return VehiculeDetailResponse.from(service.supprimerDocument(id, docId));
    }
}
