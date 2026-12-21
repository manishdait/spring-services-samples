package com.example.springsamples.tenant;

import com.openelements.spring.base.data.WithId;

import java.time.Instant;
import java.util.UUID;

public record NoteDto(UUID id, String title, Instant createdAt, Instant updatedAt)
    implements WithId {

}
