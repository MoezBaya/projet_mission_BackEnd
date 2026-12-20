package com.example.projet_mission.chauffeur.infrastructure.persistence;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "chauffeur")
@Getter
@Setter
@NoArgsConstructor
public class ChauffeurJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false, unique = true)
    private Long utilisateurId;

    @Column(name = "numero_permis", nullable = false, length = 30)
    private String numeroPermis;

    @Column(name = "categorie_permis", nullable = false, length = 10)
    private String categoriePermis;

    @Column(name = "date_expiration_permis", nullable = false)
    private LocalDate dateExpirationPermis;

    @Column(nullable = false)
    private boolean disponible;
}
