package com.gardencareflow.api.care;

import com.gardencareflow.api.common.BaseEntity;
import com.gardencareflow.api.plant.PlantInstance;
import com.gardencareflow.api.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Ocorrência de praga/doença registrada pelo usuário. */
@Getter
@Setter
@Entity
@Table(name = "pest_issues")
public class PestIssue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plant_instance_id", nullable = false)
    private PlantInstance plantInstance;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt = Instant.now();

    @Column(columnDefinition = "text", nullable = false)
    private String description;

    @Column(name = "pest_type")
    private String pestType;

    @Column(name = "action_taken", columnDefinition = "text")
    private String actionTaken;

    // TODO: fotos via Photo polimórfico (S3 + URL pré-assinada).
}
