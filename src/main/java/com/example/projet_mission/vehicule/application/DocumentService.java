package com.example.projet_mission.vehicule.application;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.shared.domain.event.ActiviteEvenement;
import com.example.projet_mission.shared.domain.event.Gravite;
import com.example.projet_mission.vehicule.application.command.DocumentCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.NiveauAlerte;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;


@Service
@Transactional
public class DocumentService {

    private final VehiculeRepository repository;
    private final VehiculeFinder finder;
    private final ApplicationEventPublisher evenements;

    public DocumentService(VehiculeRepository repository, VehiculeFinder finder,
                           ApplicationEventPublisher evenements) {
        this.repository = repository;
        this.finder = finder;
        this.evenements = evenements;
    }

    public VehiculeDto ajouter(Long vehiculeId, DocumentCommand cmd) {
        Vehicule vehicule = finder.charger(vehiculeId);
        Document document = Document.creer(cmd);
        vehicule.ajouterDocument(document);
        VehiculeDto dto = saveAndMap(vehicule);

        NiveauAlerte niveau = document.niveauAlerte();
        Gravite gravite = niveau == NiveauAlerte.EXPIRE ? Gravite.URGENT
                : niveau.estAlerte() ? Gravite.ATTENTION : Gravite.INFO;
        String echeance = document.getDateExpiration() != null
                ? " (expire le " + document.getDateExpiration() + ")" : "";
        evenements.publishEvent(new ActiviteEvenement(
                "DOCUMENT_VEHICULE_AJOUTE", gravite,
                "Document « " + document.getType().getLibelle() + " » ajouté au véhicule "
                        + vehicule.getImmatriculation() + echeance,
                "VEHICULE", vehiculeId));
        return dto;
    }

    public VehiculeDto supprimer(Long vehiculeId, Long documentId) {
        Vehicule vehicule = finder.charger(vehiculeId);
        vehicule.supprimerDocument(documentId);
        VehiculeDto dto = saveAndMap(vehicule);
        evenements.publishEvent(new ActiviteEvenement(
                "DOCUMENT_VEHICULE_SUPPRIME", Gravite.ATTENTION,
                "Un document a été supprimé du véhicule " + vehicule.getImmatriculation(),
                "VEHICULE", vehiculeId));
        return dto;
    }

    private VehiculeDto saveAndMap(Vehicule vehicule) {
        return VehiculeDto.from(repository.save(vehicule));
    }
}
