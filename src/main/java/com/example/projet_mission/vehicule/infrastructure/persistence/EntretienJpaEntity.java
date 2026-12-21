package com.example.projet_mission.vehicule.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeEntretien;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "entretien")
@Getter
@Setter
@NoArgsConstructor
public class EntretienJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeEntretien type;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "date_entretien", nullable = false)
    private LocalDate dateEntretien;

    @Column(nullable = false)
    private long kilometrage;

    @Column(length = 100)
    private String garage;

    @Column(length = 500)
    private String facture;

    @Column(precision = 12, scale = 3)
    private BigDecimal montant;

    @Column(name = "numero_facture", length = 50)
    private String numeroFacture;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private VehiculeJpaEntity vehicule;
}
