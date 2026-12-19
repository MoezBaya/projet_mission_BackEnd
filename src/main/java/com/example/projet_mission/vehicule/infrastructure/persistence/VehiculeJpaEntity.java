package com.example.projet_mission.vehicule.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;

import com.example.projet_mission.vehicule.domain.model.StatutVehicule;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "vehicule")
@Getter
@Setter
@NoArgsConstructor
public class VehiculeJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Column(nullable = false, length = 50)
    private String marque;

    @Column(nullable = false, length = 50)
    private String modele;

    @Column(nullable = false)
    private int capacite;

    @Column(nullable = false)
    private long kilometrage;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatutVehicule statut;

    // -------------------------------------------------------------------------
    // Relation vers les documents (ajoutée)
    // -------------------------------------------------------------------------

    @OneToMany(
            mappedBy = "vehicule",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<DocumentEntity> documents = new ArrayList<>();
}
