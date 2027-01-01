package com.slotwise.appointment_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "service_offerings", uniqueConstraints =
        @UniqueConstraint(name = "uk_service_business_name", columnNames = {"business_id", "name"}))
public class ServiceOffering {
    @Id @GeneratedValue @UuidGenerator
    private UUID id;
    @Column(name = "business_id", nullable = false)
    private UUID businessId;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    @Column(name = "buffer_before_minutes", nullable = false)
    private Integer bufferBeforeMinutes = 0;
    @Column(name = "buffer_after_minutes", nullable = false)
    private Integer bufferAfterMinutes = 0;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ServiceOffering() { }
    public ServiceOffering(UUID businessId, String name, String description, Integer durationMinutes,
                           BigDecimal price, Integer bufferBeforeMinutes, Integer bufferAfterMinutes) {
        this.businessId = businessId; this.name = name; this.description = description;
        this.durationMinutes = durationMinutes; this.price = price;
        this.bufferBeforeMinutes = bufferBeforeMinutes == null ? 0 : bufferBeforeMinutes;
        this.bufferAfterMinutes = bufferAfterMinutes == null ? 0 : bufferAfterMinutes;
    }
    @PrePersist void onCreate() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; }
    public UUID getBusinessId() { return businessId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public BigDecimal getPrice() { return price; }
    public Integer getBufferBeforeMinutes() { return bufferBeforeMinutes; }
    public Integer getBufferAfterMinutes() { return bufferAfterMinutes; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void update(String name, String description, Integer durationMinutes, BigDecimal price,
                       Integer before, Integer after) {
        this.name = name; this.description = description; this.durationMinutes = durationMinutes;
        this.price = price; this.bufferBeforeMinutes = before == null ? 0 : before;
        this.bufferAfterMinutes = after == null ? 0 : after;
    }
    public void deactivate() { this.active = false; }
}
