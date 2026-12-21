package com.example.projet_mission.vehicule.infrastructure.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.example.projet_mission.vehicule.domain.model.Accident;
import com.example.projet_mission.vehicule.domain.model.Document;
import com.example.projet_mission.vehicule.domain.model.Entretien;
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
        e.setDocuments(new java.util.ArrayList<>(docs));

        List<EntretienJpaEntity> entretiens = v.getEntretiens().stream()
                .map(en -> toEntretienEntity(en, e))
                .toList();
        e.setEntretiens(new java.util.ArrayList<>(entretiens));

        List<AccidentJpaEntity> accidents = v.getAccidents().stream()
                .map(a -> toAccidentEntity(a, e))
                .toList();
        e.setAccidents(new java.util.ArrayList<>(accidents));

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
        de.setOrganisme(d.getOrganisme());
        de.setVehicule(parent);
        return de;
    }

    private EntretienJpaEntity toEntretienEntity(Entretien en, VehiculeJpaEntity parent) {
        EntretienJpaEntity ee = new EntretienJpaEntity();
        ee.setId(en.getId());
        ee.setType(en.getType());
        ee.setDescription(en.getDescription());
        ee.setDateEntretien(en.getDateEntretien());
        ee.setKilometrage(en.getKilometrage());
        ee.setGarage(en.getGarage());
        ee.setFacture(en.getFacture());
        ee.setMontant(en.getMontant());
        ee.setNumeroFacture(en.getNumeroFacture());
        ee.setVehicule(parent);
        return ee;
    }

    private AccidentJpaEntity toAccidentEntity(Accident a, VehiculeJpaEntity parent) {
        AccidentJpaEntity ae = new AccidentJpaEntity();
        ae.setId(a.getId());
        ae.setType(a.getType());
        ae.setDescription(a.getDescription());
        ae.setDateAccident(a.getDateAccident());
        ae.setLieu(a.getLieu());
        ae.setConstat(a.getConstat());
        ae.setResponsable(a.isResponsable());
        ae.setNumeroDossier(a.getNumeroDossier());
        ae.setRapport(a.getRapport());
        ae.setAssureur(a.getAssureur());
        ae.setMontantDommages(a.getMontantDommages());
        ae.setVehicule(parent);
        return ae;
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
        if (e.getEntretiens() != null) {
            e.getEntretiens().forEach(ee -> v.ajouterEntretien(toEntretienDomain(ee, e.getId())));
        }
        if (e.getAccidents() != null) {
            // chargerAccident : pas d'effet de bord sur le statut au rechargement
            e.getAccidents().forEach(ae -> v.chargerAccident(toAccidentDomain(ae, e.getId())));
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
                de.getFichier(),
                de.getOrganisme());
    }

    private Entretien toEntretienDomain(EntretienJpaEntity ee, Long vehiculeId) {
        return new Entretien(
                ee.getId(),
                vehiculeId,
                ee.getType(),
                ee.getDescription(),
                ee.getDateEntretien(),
                ee.getKilometrage(),
                ee.getGarage(),
                ee.getFacture(),
                ee.getMontant(),
                ee.getNumeroFacture());
    }

    private Accident toAccidentDomain(AccidentJpaEntity ae, Long vehiculeId) {
        return new Accident(
                ae.getId(),
                vehiculeId,
                ae.getType(),
                ae.getDescription(),
                ae.getDateAccident(),
                ae.getLieu(),
                ae.getConstat(),
                ae.isResponsable(),
                ae.getNumeroDossier(),
                ae.getRapport(),
                ae.getAssureur(),
                ae.getMontantDommages());
    }
}
