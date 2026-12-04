package fr.natixis.playlist_api.dto.playlist;

import java.time.Instant;

/** Vue légère utilisée par la liste paginée (sans chargement des chansons). */
public record PlaylistSummary(
        Long id,
        String name,
        String description,
        Instant createdAt,
        Instant updatedAt,
        long songCount) {
}
