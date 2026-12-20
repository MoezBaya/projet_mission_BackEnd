package com.example.projet_mission.vehicule.infrastructure.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.List;

public interface VehiculeJpaRepository extends JpaRepository<VehiculeJpaEntity, Long> {

    boolean existsByImmatriculation(String immatriculation, Long idExclu);

    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    List<DocumentJpaEntity> documents = new ArrayList<>();

    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    List<EntretienJpaEntity> entretiens = new ArrayList<>();

    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    List<AccidentJpaEntity> accidents = new ArrayList<>();
}
