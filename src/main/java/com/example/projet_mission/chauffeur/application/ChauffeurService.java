package com.example.projet_mission.chauffeur.application;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.chauffeur.application.command.ChauffeurCommand;
import com.example.projet_mission.chauffeur.application.dto.ChauffeurDto;
import com.example.projet_mission.chauffeur.domain.model.Chauffeur;
import com.example.projet_mission.chauffeur.domain.port.ChauffeurRepository;
import com.example.projet_mission.identity.domain.model.Utilisateur;
import com.example.projet_mission.identity.domain.port.UtilisateurRepository;
import com.example.projet_mission.shared.domain.exception.BusinessException;
import com.example.projet_mission.shared.domain.exception.ConflictException;
import com.example.projet_mission.shared.domain.event.ActiviteEvenement;
import com.example.projet_mission.shared.domain.event.Gravite;
import com.example.projet_mission.shared.domain.exception.NotFoundException;

@Service
@Transactional
public class ChauffeurService {

    private final ChauffeurRepository repository;
    private final UtilisateurRepository utilisateurRepository;
    private final ApplicationEventPublisher evenements;

    public ChauffeurService(ChauffeurRepository repository,
                            UtilisateurRepository utilisateurRepository,
                            ApplicationEventPublisher evenements) {
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
        this.evenements = evenements;
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    public ChauffeurDto creer(ChauffeurCommand cmd) {
        verifierUtilisateurExiste(cmd.utilisateurId());
        verifierUtilisateurNonLie(cmd.utilisateurId(), null);

        Chauffeur chauffeur = new Chauffeur(
                cmd.utilisateurId(),
                cmd.numeroPermis(),
                cmd.categoriePermis(),
                cmd.dateExpirationPermis());

        Chauffeur enregistre = repository.save(chauffeur);
        evenements.publishEvent(new ActiviteEvenement(
                "CHAUFFEUR_CREE", Gravite.INFO,
                "Nouveau chauffeur enregistré (permis N° " + enregistre.getNumeroPermis()
                        + ", expire le " + enregistre.getDateExpirationPermis() + ")",
                "CHAUFFEUR", enregistre.getId()));
        return toDto(enregistre);
    }

    public ChauffeurDto modifier(Long id, ChauffeurCommand cmd) {
        Chauffeur chauffeur = charger(id);
        verifierUtilisateurNonLie(cmd.utilisateurId(), id);

        chauffeur.modifierPermis(
                cmd.numeroPermis(),
                cmd.categoriePermis(),
                cmd.dateExpirationPermis());

        Chauffeur enregistre = repository.save(chauffeur);
        evenements.publishEvent(new ActiviteEvenement(
                "CHAUFFEUR_MODIFIE", Gravite.INFO,
                "Le permis N° " + enregistre.getNumeroPermis() + " a été mis à jour (expire le "
                        + enregistre.getDateExpirationPermis() + ")",
                "CHAUFFEUR", enregistre.getId()));
        return toDto(enregistre);
    }

    public ChauffeurDto marquerDisponible(Long id) {
        Chauffeur chauffeur = charger(id);
        chauffeur.marquerDisponible();
        return toDto(repository.save(chauffeur));
    }

    public ChauffeurDto marquerIndisponible(Long id) {
        Chauffeur chauffeur = charger(id);
        chauffeur.marquerIndisponible();
        return toDto(repository.save(chauffeur));
    }

    public void supprimer(Long id) {
        charger(id);
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public ChauffeurDto trouver(Long id) {
        return toDto(charger(id));
    }

    @Transactional(readOnly = true)
    public Page<ChauffeurDto> lister(Pageable pageable) {
        return repository.findAll(pageable).map(this::toDto);
    }

    // -------------------------------------------------------------------------
    // Vérifications métier exposées
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public void verifierPermisValide(Long chauffeurId) {
        Chauffeur c = charger(chauffeurId);
        if (!c.permisValide()) {
            throw new BusinessException(
                    "Le permis du chauffeur " + chauffeurId + " n'est pas valide");
        }
    }

    // -------------------------------------------------------------------------
    // Helpers privés
    // -------------------------------------------------------------------------

    private Chauffeur charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Chauffeur introuvable : " + id));
    }

    private void verifierUtilisateurExiste(Long utilisateurId) {
        if (utilisateurRepository.findById(utilisateurId).isEmpty()) {
            throw new NotFoundException(
                    "Utilisateur introuvable : " + utilisateurId);
        }
    }

    private void verifierUtilisateurNonLie(Long utilisateurId, Long idExclu) {
        if (repository.existsByUtilisateurId(utilisateurId, idExclu)) {
            throw new ConflictException(
                    "Cet utilisateur est déjà lié à un chauffeur");
        }
    }

    private ChauffeurDto toDto(Chauffeur c) {
        Utilisateur u = utilisateurRepository.findById(c.getUtilisateurId())
                .orElseThrow(() -> new NotFoundException(
                        "Utilisateur introuvable : " + c.getUtilisateurId()));
        return ChauffeurDto.from(
                c,
                u.getNom(),
                u.getPrenom(),
                u.getEmail(),
                u.getTelephone());
    }
}
