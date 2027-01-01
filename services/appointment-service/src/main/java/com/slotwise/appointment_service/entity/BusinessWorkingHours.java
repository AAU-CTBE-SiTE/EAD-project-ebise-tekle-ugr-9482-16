package com.slotwise.appointment_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "business_working_hours", uniqueConstraints =
        @UniqueConstraint(name = "uk_business_working_day", columnNames = {"business_id", "day_of_week"}))
public class BusinessWorkingHours {
    @Id @GeneratedValue @UuidGenerator private UUID id;
    @Column(name = "business_id", nullable = false) private UUID businessId;
    @Enumerated(EnumType.STRING) @Column(name = "day_of_week", nullable = false, length = 12) private DayOfWeek dayOfWeek;
    @Column(nullable = false) private boolean closed;
    @Column(name = "opens_at") private LocalTime opensAt;
    @Column(name = "closes_at") private LocalTime closesAt;
    protected BusinessWorkingHours() { }
    public BusinessWorkingHours(UUID businessId, DayOfWeek day, boolean closed, LocalTime opensAt, LocalTime closesAt) {
        this.businessId = businessId; this.dayOfWeek = day; this.closed = closed; this.opensAt = opensAt; this.closesAt = closesAt;
    }
    public void update(boolean closed, LocalTime opensAt, LocalTime closesAt) { this.closed = closed; this.opensAt = opensAt; this.closesAt = closesAt; }
    public UUID getId() { return id; } public UUID getBusinessId() { return businessId; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; } public boolean isClosed() { return closed; }
    public LocalTime getOpensAt() { return opensAt; } public LocalTime getClosesAt() { return closesAt; }
}
