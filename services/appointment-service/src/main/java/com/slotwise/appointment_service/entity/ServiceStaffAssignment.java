package com.slotwise.appointment_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "service_staff_assignments", uniqueConstraints =
        @UniqueConstraint(name = "uk_service_staff_assignment", columnNames = {"business_id", "service_id", "staff_user_id"}))
public class ServiceStaffAssignment {
    @Id @GeneratedValue @UuidGenerator private UUID id;
    @Column(name = "business_id", nullable = false) private UUID businessId;
    @Column(name = "service_id", nullable = false) private UUID serviceId;
    @Column(name = "staff_user_id", nullable = false) private UUID staffUserId;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    protected ServiceStaffAssignment() { }
    public ServiceStaffAssignment(UUID businessId, UUID serviceId, UUID staffUserId) {
        this.businessId = businessId; this.serviceId = serviceId; this.staffUserId = staffUserId;
    }
    @PrePersist void onCreate() { createdAt = Instant.now(); }
    public UUID getId() { return id; }
    public UUID getBusinessId() { return businessId; }
    public UUID getServiceId() { return serviceId; }
    public UUID getStaffUserId() { return staffUserId; }
}
