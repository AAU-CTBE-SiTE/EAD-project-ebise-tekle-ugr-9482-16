package com.slotwise.appointment_service.dto;

import java.util.UUID;

public record StaffAssignmentResponse(UUID assignmentId, UUID businessId,
                                      UUID serviceId, UUID staffUserId) { }
