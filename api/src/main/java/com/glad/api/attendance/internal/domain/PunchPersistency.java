package com.glad.api.attendance.internal.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PunchPersistency {

    Punch save(Punch punch);

    Optional<Punch> findById(UUID id);

    List<Punch> findByEmployeeId(UUID employeeId);

    Optional<Punch> findByIdempotencyKey(UUID idempotencyKey);
}
