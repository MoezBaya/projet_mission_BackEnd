package com.example.projet_mission.shared.storage;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.NotFoundException;

/** Téléversement et consultation (authentifiée) des photos de factures, constats et papiers. */
@RestController
@RequestMapping("/v1/api/fichiers")
@PreAuthorize("hasAnyRole('DIRECTEUR', 'DIRECTEUR_LOGISTIQUE', 'CHEF_DE_PARC')")
public class FichierController {

    private final FichierStockage stockage;

    public FichierController(FichierStockage stockage) {
        this.stockage = stockage;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> televerser(@RequestParam("fichier") MultipartFile fichier) {
        byte[] contenu = lire(fichier);
        TypeFichier type = TypeFichier.detecter(contenu);
        if (type == null) {
            throw new BusinessException("Format non accepté : JPEG, PNG ou PDF uniquement");
        }
        return Map.of("fichier", stockage.enregistrer(contenu, type));
    }

    @GetMapping("/{nom}")
    public ResponseEntity<byte[]> consulter(@PathVariable String nom) {
        FichierStockage.FichierLu fichier = stockage.lire(nom)
                .orElseThrow(() -> new NotFoundException("Fichier introuvable"));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fichier.contentType()))
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Disposition", "inline")
                .body(fichier.contenu());
    }

    private static byte[] lire(MultipartFile fichier) {
        try {
            return fichier.getBytes();
        } catch (IOException e) {
            throw new BusinessException("Impossible de lire le fichier");
        }
    }
}
