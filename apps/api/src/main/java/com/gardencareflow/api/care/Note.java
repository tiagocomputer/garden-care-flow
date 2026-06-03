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

@Getter
@Setter
@Entity
@Table(name = "notes")
public class Note extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plant_instance_id", nullable = false)
    private PlantInstance plantInstance;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String content;
}
