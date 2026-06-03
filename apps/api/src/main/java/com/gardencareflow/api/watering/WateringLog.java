package com.gardencareflow.api.watering;

import com.gardencareflow.api.common.BaseEntity;
import com.gardencareflow.api.plant.PlantInstance;
import com.gardencareflow.api.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/** Registro de uma rega efetuada. */
@Getter
@Setter
@Entity
@Table(name = "watering_logs",
        uniqueConstraints = @UniqueConstraint(name = "uq_watering_user_client",
                columnNames = {"user_id", "client_id"}))
public class WateringLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plant_instance_id", nullable = false)
    private PlantInstance plantInstance;

    @Column(name = "watered_at", nullable = false)
    private Instant wateredAt;

    @Column(name = "amount_ml")
    private Integer amountMl;

    @Column(columnDefinition = "text")
    private String notes;

    /** UUID gerado no cliente para idempotência (evita rega duplicada em retries offline). */
    @Column(name = "client_id")
    private UUID clientId;
}
