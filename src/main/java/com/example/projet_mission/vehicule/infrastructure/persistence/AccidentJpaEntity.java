package com.example.projet_mission.vehicule.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.projet_mission.vehicule.domain.model.TypeAccident;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "accident")
@Getter
@Setter
@NoArgsConstructor
public class AccidentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeAccident type;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "date_accident", nullable = false)
    private LocalDate dateAccident;

    @Column(nullable = false, length = 200)
    private String lieu;

    @Column(length = 500)
    private String constat;

    @Column(nullable = false)
    private boolean responsable;

    @Column(name = "numero_dossier", length = 50)
    private String numeroDossier;

    @Column(length = 500)
    private String rapport;

    @Column(length = 100)
    private String assureur;

    @Column(name = "montant_dommages", precision = 12, scale = 3)
    private BigDecimal montantDommages;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private VehiculeJpaEntity vehicule;
}
