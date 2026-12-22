package com.example.springsamples.core.bookcover;

import java.util.UUID;
import org.jspecify.annotations.NonNull;

public record BookCoverDto(@NonNull UUID bookId, @NonNull UUID coverId) {}
