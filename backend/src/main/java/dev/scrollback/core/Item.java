package dev.scrollback.core;

public record Item(
    String id,
    String url,
    String title,
    String category,
    String summary,
    String checklist,
    String transcript,
    Visibility visibility,
    ItemStatus status,
    String error,
    String createdAt) {}
