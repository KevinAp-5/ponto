package com.glad.api.attendance.internal.domain;

import java.time.Instant;
import java.util.UUID;

public class Punch {

    private UUID id;
    private UUID employeeId;
    private PunchType type;
    private Instant clientTimestamp;
    private Instant serverReceiveAt;
    private UUID idempotencyKey;
    private String photoStorageKey;

    private Punch (
        UUID id,
        UUID employeeId,
        PunchType type,
        Instant clientTimestamp,
        Instant serverReceiveAt,
        UUID idempotencyKey,
        String photoStorageKey
    )
    {
        this.id = id;
        this.employeeId = employeeId;
        this.type = type;
        this.clientTimestamp = clientTimestamp;
        this.serverReceiveAt = serverReceiveAt;
        this.idempotencyKey = idempotencyKey;
        this.photoStorageKey = photoStorageKey;
    }

    public static Punch create(
        UUID employeeId,
        PunchType type,
        Instant clientTimestamp,
        Instant serverReceiveAt,
        UUID idempotencyKey,
        String photoStorageKey
    )
    {
        return new Punch(
            UUID.randomUUID(),
            employeeId,
            type,
            clientTimestamp,
            serverReceiveAt,
            idempotencyKey,
            photoStorageKey
        );
    }

    public static Punch restore(
        UUID id,
        UUID employeeId,
        PunchType type,
        Instant clientTimestamp,
        Instant serverReceiveAt,
        UUID idempotencyKey,
        String photoStorageKey
    )
    {
        return new Punch(
            id,
            employeeId,
            type,
            clientTimestamp,
            serverReceiveAt,
            idempotencyKey,
            photoStorageKey
        );
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public PunchType getType() {
        return type;
    }

    public Instant getClientTimestamp() {
        return clientTimestamp;
    }

    public Instant getServerReceiveAt() {
        return serverReceiveAt;
    }

    public UUID getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getPhotoStorageKey() {
        return photoStorageKey;
    }
}
