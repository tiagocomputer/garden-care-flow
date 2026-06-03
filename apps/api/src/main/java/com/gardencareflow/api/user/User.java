package com.gardencareflow.api.user;

import com.gardencareflow.api.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String timezone = "America/Sao_Paulo";

    @Column(nullable = false)
    private String locale = "pt-BR";

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;
}
