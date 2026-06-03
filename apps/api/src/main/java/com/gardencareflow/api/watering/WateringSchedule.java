package com.gardencareflow.api.watering;

import com.gardencareflow.api.common.BaseEntity;
import com.gardencareflow.api.plant.PlantInstance;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

/** Configuração de rega de uma planta (frequência + horário preferido). */
@Getter
@Setter
@Entity
@Table(name = "watering_schedules")
public class WateringSchedule extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plant_instance_id", nullable = false, unique = true)
    private PlantInstance plantInstance;

    @Column(name = "frequency_days", nullable = false)
    private int frequencyDays = 2;

    @Column(name = "preferred_time", nullable = false)
    private LocalTime preferredTime = LocalTime.of(8, 0);

    @Column(nullable = false)
    private boolean active = true;
}
