package com.polishpro.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "service_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategory category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer price;        // whole rupees

    private String imageKey;

    private String imageUrl;

    @Column(nullable = false)
    private boolean active;       // false = deleted
}