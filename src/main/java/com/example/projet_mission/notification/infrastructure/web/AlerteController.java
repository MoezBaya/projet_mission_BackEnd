package com.example.projet_mission.notification.infrastructure.web;

import java.util.List;
import java.util.Objects;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.projet_mission.identity.infrastructure.security.CustomUserDetails;
import com.example.projet_mission.notification.application.AlerteService;
import com.example.projet_mission.notification.application.dto.AlerteDto;

@RestController
@RequestMapping("/v1/api/alertes")
public class AlerteController {

    private final AlerteService service;

    public AlerteController(AlerteService service) {
        this.service = service;
    }

    /** Le personnel voit toutes les alertes ; un chauffeur ne voit que celles de son permis. */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<AlerteDto> lister(@AuthenticationPrincipal CustomUserDetails utilisateur) {
        boolean personnel = utilisateur.getIdentifiants().role().estPersonnel();
        return service.lister().stream()
                .filter(a -> personnel || Objects.equals(a.utilisateurId(), utilisateur.getUtilisateurId()))
                .toList();
    }
}
