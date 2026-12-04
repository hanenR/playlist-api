package fr.natixis.playlist_api.dto.playlist;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 *Ajout d'une chanson à une playlist.
 *
 * @param songId   identifiant de la chanson à ajouter (obligatoire)
 * @param position index d'insertion (≥ 0), optionnel : s'il est absent, la chanson est ajoutée à la fin
 */
public record AddSongRequest(
        @NotNull Long songId,
        @Min(0) Integer position) {
}
