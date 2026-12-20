package com.example.projet_mission.notification.infrastructure.web;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.example.projet_mission.identity.infrastructure.security.CustomUserDetails;
import com.example.projet_mission.notification.application.NotificationService;
import com.example.projet_mission.notification.application.dto.NotificationDto;
import com.example.projet_mission.notification.infrastructure.web.dto.NotificationResponse;

@RestController
@RequestMapping("/v1/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Page<NotificationResponse> lister(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Pageable pageable) {
        return service.lister(userDetails.getUtilisateurId(), pageable)
                .map(NotificationResponse::from);
    }

    @GetMapping("/non-lues/count")
    @PreAuthorize("isAuthenticated()")
    public long compterNonLues(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return service.compterNonLues(userDetails.getUtilisateurId());
    }

    @GetMapping("/non-lues")
    @PreAuthorize("isAuthenticated()")
    public List<NotificationResponse> listerNonLues(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return service.listerNonLues(userDetails.getUtilisateurId())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @PatchMapping("/{id}/lue")
    @PreAuthorize("isAuthenticated()")
    public NotificationResponse marquerLue(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        NotificationDto dto = service.marquerLue(id, userDetails.getUtilisateurId());
        return NotificationResponse.from(dto);
    }

    @PatchMapping("/lues")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> marquerToutesLues(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        service.marquerToutesLues(userDetails.getUtilisateurId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> supprimer(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        service.supprimer(id, userDetails.getUtilisateurId());
        return ResponseEntity.noContent().build();
    }
}