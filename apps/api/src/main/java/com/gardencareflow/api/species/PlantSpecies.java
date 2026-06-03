package com.gardencareflow.api.species;

import com.gardencareflow.api.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Catálogo de espécies (dado de referência, compartilhado entre usuários). */
@Getter
@Setter
@Entity
@Table(name = "plant_species")
public class PlantSpecies extends BaseEntity {

    @Column(name = "common_name", nullable = false)
    private String commonName;

    @Column(name = "scientific_name")
    private String scientificName;

    @Column(name = "ideal_soil_type")
    private String idealSoilType;

    @Column(name = "ph_min")
    private Double phMin;

    @Column(name = "ph_max")
    private Double phMax;

    @Column(name = "planting_depth_cm")
    private Double plantingDepthCm;

    @Column(name = "spacing_cm")
    private Double spacingCm;

    @Column(name = "waterings_per_week", nullable = false)
    private int wateringsPerWeek = 3;

    @Column(name = "avg_germination_days", nullable = false)
    private int avgGerminationDays;

    @Column(name = "avg_harvest_days", nullable = false)
    private int avgHarvestDays;

    @Column(name = "needs_transplant", nullable = false)
    private boolean needsTransplant = false;

    /** Dias após o plantio em que o transplante é recomendado (quando aplicável). */
    @Column(name = "transplant_offset_days")
    private Integer transplantOffsetDays;

    @Column(name = "transplant_instructions", columnDefinition = "text")
    private String transplantInstructions;

    @Column(name = "pest_tips", columnDefinition = "text")
    private String pestTips;

    @Column(name = "fertilizing_tips", columnDefinition = "text")
    private String fertilizingTips;

    @Column(name = "soil_preparation_steps", columnDefinition = "text")
    private String soilPreparationSteps;
}
