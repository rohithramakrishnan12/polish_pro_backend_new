package com.polishpro.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "service_categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;          // home, office, deep

    @Column(nullable = false)
    private String title;

    @Column(length = 500)
    private String description;

    private String imageKey;      // the frontend maps this to an image in assets
}