package com.gardencareflow.api.plant;

import com.gardencareflow.api.common.BaseEntity;
import com.gardencareflow.api.garden.Garden;
import com.gardencareflow.api.species.PlantSpecies;
import com.gardencareflow.api.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** Uma planta concreta cultivada pelo usuário (instância de uma espécie). */
@Getter
@Setter
@Entity
@Table(name = "plant_instances")
public class PlantInstance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "garden_id", nullable = false)
    private Garden garden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "species_id", nullable = false)
    private PlantSpecies species;

    @Column(nullable = false)
    private String nickname;

    @Column(name = "planting_date", nullable = false)
    private LocalDate plantingDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlantOrigin origin = PlantOrigin.SEED;

    @Column(name = "expected_germination_date")
    private LocalDate expectedGerminationDate;

    @Column(name = "expected_harvest_date")
    private LocalDate expectedHarvestDate;

    @Column(name = "expected_transplant_date")
    private LocalDate expectedTransplantDate;

    @Column(name = "needs_transplant", nullable = false)
    private boolean needsTransplant = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlantStatus status = PlantStatus.SEMEADA;
}
