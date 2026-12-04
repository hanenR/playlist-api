package fr.natixis.playlist_api.dto.song;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
/**
 * Corps de requête pour la création ou la modification de song.
 *
 * @param title           titre de song (obligatoire, 255 caractères max)
 * @param artist          nom de l'artiste (obligatoire, 255 caractères max)
 * @param genre           genre musical (obligatoire, 255 caractères max)
 * @param durationSeconds durée en secondes (strictement positive)
 * @param releaseYear     année de sortie, optionnelle (entre 1900 et 2100)
 */
public record SongRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String artist,
        @NotBlank @Size(max = 255) String genre,
        @Positive int durationSeconds,
        @Min(1900) @Max(2100) Integer releaseYear) {
}
