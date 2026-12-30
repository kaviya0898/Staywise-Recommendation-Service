package com.staywise.Recommendation_Service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "geocoded_location")
public class HashedGeocode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_hash_id")
    private Long addressHashId;

    @Column(name = "address_hash", nullable = false, unique = true, length = 64)
    private String addressHash;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    @PreUpdate
    protected void onTimestamp() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
