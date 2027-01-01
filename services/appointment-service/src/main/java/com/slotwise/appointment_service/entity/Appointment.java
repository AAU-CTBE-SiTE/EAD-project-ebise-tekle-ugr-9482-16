package com.slotwise.appointment_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

@Entity
@Table(name = "appointments", indexes = {
    @Index(name = "idx_appointment_staff_date", columnList = "business_id,staff_user_id,appointment_date"),
    @Index(name = "idx_appointment_customer_date", columnList = "customer_email,appointment_date")
})
public class Appointment {
    @Id @GeneratedValue @UuidGenerator private UUID id;
    @Column(name="business_id", nullable=false) private UUID businessId;
    @Column(name="service_id", nullable=false) private UUID serviceId;
    @Column(name="service_name", nullable=false, length=120) private String serviceName;
    @Column(name="customer_email", nullable=false, length=255) private String customerEmail;
    @Column(name="staff_user_id", nullable=false) private UUID staffUserId;
    @Column(name="appointment_date", nullable=false) private LocalDate appointmentDate;
    @Column(name="starts_at", nullable=false) private LocalTime startsAt;
    @Column(name="ends_at", nullable=false) private LocalTime endsAt;
    @Column(name="blocked_start_at", nullable=false) private LocalDateTime blockedStartAt;
    @Column(name="blocked_end_at", nullable=false) private LocalDateTime blockedEndAt;
    @Column(name="duration_minutes", nullable=false) private Integer durationMinutes;
    @Column(name="buffer_before_minutes", nullable=false) private Integer bufferBeforeMinutes;
    @Column(name="buffer_after_minutes", nullable=false) private Integer bufferAfterMinutes;
    @Column(name="price_snapshot", nullable=false, precision=10, scale=2) private BigDecimal priceSnapshot;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private AppointmentStatus status = AppointmentStatus.PENDING;
    @Version private long version;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;

    protected Appointment() {}
    public Appointment(UUID businessId, UUID serviceId, String serviceName, String customerEmail,
            UUID staffUserId, LocalDate appointmentDate, LocalTime startsAt, LocalTime endsAt,
            LocalDateTime blockedStartAt, LocalDateTime blockedEndAt, Integer durationMinutes,
            Integer bufferBeforeMinutes, Integer bufferAfterMinutes, BigDecimal priceSnapshot) {
        this.businessId=businessId; this.serviceId=serviceId; this.serviceName=serviceName;
        this.customerEmail=customerEmail; this.staffUserId=staffUserId; this.appointmentDate=appointmentDate;
        this.startsAt=startsAt; this.endsAt=endsAt; this.blockedStartAt=blockedStartAt;
        this.blockedEndAt=blockedEndAt; this.durationMinutes=durationMinutes;
        this.bufferBeforeMinutes=bufferBeforeMinutes; this.bufferAfterMinutes=bufferAfterMinutes;
        this.priceSnapshot=priceSnapshot; this.status=AppointmentStatus.PENDING;
    }
    @PrePersist void onCreate() { Instant now=Instant.now(); createdAt=now; updatedAt=now; }
    @PreUpdate void onUpdate() { updatedAt=Instant.now(); }
    public void reschedule(UUID staffUserId, LocalDate date, LocalTime start, LocalTime end,
            LocalDateTime blockedStart, LocalDateTime blockedEnd) {
        this.staffUserId=staffUserId; this.appointmentDate=date; this.startsAt=start;
        this.endsAt=end; this.blockedStartAt=blockedStart; this.blockedEndAt=blockedEnd;
    }
    public void changeStatus(AppointmentStatus status) { this.status=status; }
    public UUID getId(){return id;} public UUID getBusinessId(){return businessId;}
    public UUID getServiceId(){return serviceId;} public String getServiceName(){return serviceName;}
    public String getCustomerEmail(){return customerEmail;} public UUID getStaffUserId(){return staffUserId;}
    public LocalDate getAppointmentDate(){return appointmentDate;} public LocalTime getStartsAt(){return startsAt;}
    public LocalTime getEndsAt(){return endsAt;} public LocalDateTime getBlockedStartAt(){return blockedStartAt;}
    public LocalDateTime getBlockedEndAt(){return blockedEndAt;} public Integer getDurationMinutes(){return durationMinutes;}
    public Integer getBufferBeforeMinutes(){return bufferBeforeMinutes;} public Integer getBufferAfterMinutes(){return bufferAfterMinutes;}
    public BigDecimal getPriceSnapshot(){return priceSnapshot;} public AppointmentStatus getStatus(){return status;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
