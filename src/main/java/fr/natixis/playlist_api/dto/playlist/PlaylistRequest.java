package fr.natixis.playlist_api.dto.playlist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
/**
 * Création ou la mise à jour d'une playlist.
 *
 * @param name        nom de la playlist (obligatoire, 100 caractères max)
 * @param description description facultative de la playlist (500 caractères max)
 */
public record PlaylistRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description) {
}
