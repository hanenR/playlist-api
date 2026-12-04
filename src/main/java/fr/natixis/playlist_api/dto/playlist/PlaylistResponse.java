package fr.natixis.playlist_api.dto.playlist;

import java.time.Instant;
import java.util.List;
/**
 * Représentation d'une playlist renvoyée par l'API.
 *
 * @param id                   identifiant unique de la playlist
 * @param name                 nom de la playlist
 * @param description          description libre de la playlist
 * @param createdAt            date de création
 * @param updatedAt            date de dernière modification
 * @param songCount            nombre de morceaux dans la playlist
 * @param totalDurationSeconds durée totale de la playlist, en secondes
 * @param songs                morceaux ordonnés de la playlist
 */
public record PlaylistResponse(
        Long id,
        String name,
        String description,
        Instant createdAt,
        Instant updatedAt,
        int songCount,
        long totalDurationSeconds,
        List<EntryResponse> songs) {
}
