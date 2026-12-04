package fr.natixis.playlist_api.dto.song;
/**
 * Représentation d'un song renvoyée par l'API.
 *
 * @param id              identifiant unique du song
 * @param title           titre du song
 * @param artist          nom de l'artiste
 * @param genre           genre musical
 * @param durationSeconds durée du song, en secondes
 * @param releaseYear     année de sortie (peut être {@code null} si inconnue)
 */
public record SongResponse(
        Long id,
        String title,
        String artist,
        String genre,
        int durationSeconds,
        Integer releaseYear) {
}
