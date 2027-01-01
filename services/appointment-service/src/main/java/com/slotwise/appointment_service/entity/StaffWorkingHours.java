package com.slotwise.appointment_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "staff_working_hours", uniqueConstraints =
        @UniqueConstraint(name = "uk_staff_working_day", columnNames = {"business_id", "staff_user_id", "day_of_week"}))
public class StaffWorkingHours {
    @Id @GeneratedValue @UuidGenerator private UUID id;
    @Column(name = "business_id", nullable = false) private UUID businessId;
    @Column(name = "staff_user_id", nullable = false) private UUID staffUserId;
    @Enumerated(EnumType.STRING) @Column(name = "day_of_week", nullable = false, length = 12) private DayOfWeek dayOfWeek;
    @Column(name = "day_off", nullable = false) private boolean dayOff;
    @Column(name = "starts_at") private LocalTime startsAt;
    @Column(name = "ends_at") private LocalTime endsAt;
    protected StaffWorkingHours() { }
    public StaffWorkingHours(UUID businessId, UUID staffUserId, DayOfWeek day, boolean dayOff, LocalTime startsAt, LocalTime endsAt) {
        this.businessId = businessId; this.staffUserId = staffUserId; this.dayOfWeek = day; this.dayOff = dayOff; this.startsAt = startsAt; this.endsAt = endsAt;
    }
    public void update(boolean dayOff, LocalTime startsAt, LocalTime endsAt) { this.dayOff = dayOff; this.startsAt = startsAt; this.endsAt = endsAt; }
    public UUID getId() { return id; } public UUID getBusinessId() { return businessId; }
    public UUID getStaffUserId() { return staffUserId; } public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public boolean isDayOff() { return dayOff; } public LocalTime getStartsAt() { return startsAt; } public LocalTime getEndsAt() { return endsAt; }
}
