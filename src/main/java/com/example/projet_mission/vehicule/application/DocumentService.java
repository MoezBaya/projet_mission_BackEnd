package com.example.projet_mission.vehicule.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.vehicule.application.command.DocumentCommand;
import com.example.projet_mission.vehicule.application.dto.VehiculeDto;
import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.Vehicule;
import com.example.projet_mission.vehicule.domain.port.VehiculeRepository;


@Service
@Transactional
public class DocumentService {

    private final VehiculeRepository repository;
    private final VehiculeFinder finder;

    public DocumentService(VehiculeRepository repository, VehiculeFinder finder) {
        this.repository = repository;
        this.finder = finder;
    }

    public VehiculeDto ajouter(Long vehiculeId, DocumentCommand cmd) {
        Vehicule vehicule = finder.charger(vehiculeId);
        vehicule.ajouterDocument(Document.creer(cmd));
        return saveAndMap(vehicule);
    }

    public VehiculeDto supprimer(Long vehiculeId, Long documentId) {
        Vehicule vehicule = finder.charger(vehiculeId);
        vehicule.supprimerDocument(documentId);
        return saveAndMap(vehicule);
    }

    private VehiculeDto saveAndMap(Vehicule vehicule) {
        return VehiculeDto.from(repository.save(vehicule));
    }
}
