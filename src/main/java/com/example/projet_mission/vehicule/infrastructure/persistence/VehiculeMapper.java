package com.example.projet_mission.vehicule.infrastructure.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.StatutVehicule;
import com.example.projet_mission.vehicule.domain.model.Vehicule;


@Component
class VehiculeMapper {

    // -------------------------------------------------------------------------
    // Domain → Entity
    // -------------------------------------------------------------------------

    VehiculeJpaEntity toEntity(Vehicule v) {
        VehiculeJpaEntity e = new VehiculeJpaEntity();
        e.setId(v.getId());
        e.setImmatriculation(v.getImmatriculation());
        e.setMarque(v.getMarque());
        e.setModele(v.getModele());
        e.setCapacite(v.getCapacite());
        e.setKilometrage(v.getKilometrage());
        e.setStatut(v.getStatut());

        List<DocumentJpaEntity> docs = v.getDocuments().stream()
                .map(d -> toDocumentEntity(d, e))
                .toList();
        e.setDocuments(docs);

        return e;
    }

    private DocumentJpaEntity toDocumentEntity(Document d, VehiculeJpaEntity parent) {
        DocumentJpaEntity de = new DocumentJpaEntity();
        de.setId(d.getId());
        de.setType(d.getType());
        de.setNumero(d.getNumero());
        de.setDateEmission(d.getDateEmission());
        de.setDateExpiration(d.getDateExpiration());
        de.setFichier(d.getFichier());
        de.setVehicule(parent);
        return de;
    }

    // -------------------------------------------------------------------------
    // Entity → Domain
    // -------------------------------------------------------------------------

    Vehicule toDomain(VehiculeJpaEntity e) {
        Vehicule v = new Vehicule(
                e.getId(),
                e.getImmatriculation(),
                e.getMarque(),
                e.getModele(),
                e.getCapacite(),
                e.getKilometrage(),
                e.getStatut() != null ? e.getStatut() : StatutVehicule.DISPONIBLE);

        if (e.getDocuments() != null) {
            e.getDocuments().forEach(de -> v.ajouterDocument(toDocumentDomain(de)));
        }

        return v;
    }

    private Document toDocumentDomain(DocumentJpaEntity de) {
        return new Document(
                de.getId(),
                de.getType(),
                de.getNumero(),
                de.getDateEmission(),
                de.getDateExpiration(),
                de.getFichier());
    }
}

