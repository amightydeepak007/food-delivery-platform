package com.microservices.food.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "USERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends Auditable implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "USER_ID", updatable = false, nullable = false)
    private UUID userId;

    @Column(name = "USER_NAME", unique = true, nullable = false)
    private String userName;

    @Column(name = "EMAIL", unique = true, nullable = false)
    private String email;

    @Column(name = "PASSWORD", nullable = false)
    private String passwordHash;

    @Column(name = "MOBILE", nullable = false)
    private String mobileNumber;

    @Column(name = "IS_ACTIVE")
    private boolean active;

    @Column(name = "ADDRESS", nullable = false)
    private String address;
}