package com.example.springsamples.tenant;

import jakarta.validation.constraints.NotBlank;

public record NoteCreateDto(@NotBlank String title) {
}
