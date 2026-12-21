package com.example.springsamples.mcp;

/** Simple record representing a Book Entity */
public record BookDto(
    String id, String title, String author, int publishedYear, String genre, boolean available) {}
