package com.example.projet_mission.vehicule.application;

import java.time.LocalDate;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.shared.domain.event.ActiviteEvenement;
import com.example.projet_mission.shared.domain.event.Gravite;
import com.example.projet_mission.vehicule.application.command.EntretienCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Entretien;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;

@Service
@Transactional
public class EntretienService {

    private final VehiculeRepository repository;
    private final VehiculeFinder finder;
    private final ApplicationEventPublisher evenements;

    public EntretienService(VehiculeRepository repository, VehiculeFinder finder,
                            ApplicationEventPublisher evenements) {
        this.repository = repository;
        this.finder = finder;
        this.evenements = evenements;
    }

    public VehiculeDto ajouter(Long vehiculeId, EntretienCommand cmd) {
        Vehicule vehicule = finder.charger(vehiculeId);
        Entretien entretien = new Entretien(
                null,
                vehiculeId,
                cmd.type(),
                cmd.description(),
                cmd.dateEntretien(),
                cmd.kilometrage(),
                cmd.garage(),
                cmd.facture(),
                cmd.montant(),
                cmd.numeroFacture());
        vehicule.ajouterEntretien(entretien);
        VehiculeDto dto = saveAndMap(vehicule);

        boolean planifie = cmd.dateEntretien().isAfter(LocalDate.now());
        evenements.publishEvent(new ActiviteEvenement(
                "ENTRETIEN_AJOUTE", Gravite.INFO,
                (planifie ? "Entretien planifié" : "Entretien enregistré")
                        + " (" + cmd.type().getLibelle() + ") pour le véhicule "
                        + vehicule.getImmatriculation() + " le " + cmd.dateEntretien(),
                "VEHICULE", vehiculeId));
        return dto;
    }

    public VehiculeDto supprimer(Long vehiculeId, Long entretienId) {
        Vehicule vehicule = finder.charger(vehiculeId);
        vehicule.supprimerEntretien(entretienId);
        VehiculeDto dto = saveAndMap(vehicule);
        evenements.publishEvent(new ActiviteEvenement(
                "ENTRETIEN_SUPPRIME", Gravite.ATTENTION,
                "Un entretien a été supprimé de l'historique du véhicule "
                        + vehicule.getImmatriculation(),
                "VEHICULE", vehiculeId));
        return dto;
    }

    private VehiculeDto saveAndMap(Vehicule vehicule) {
        return VehiculeDto.from(repository.save(vehicule));
    }
}
