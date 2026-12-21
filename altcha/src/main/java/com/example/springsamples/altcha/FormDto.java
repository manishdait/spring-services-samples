package com.example.springsamples.altcha;

import jakarta.validation.constraints.NotBlank;

/**
 * Represents the data submitted through the public contact form.
 *
 * @param altcha the ALTCHA verification payload used to prevent automated submissions
 * @param text the message submitted through the contact form
 */
public record FormDto(@NotBlank String altcha, @NotBlank String text) {}
