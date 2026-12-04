package fr.natixis.playlist_api.dto.playlist;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
/**
 * Déplacement d'un song au sein d'une playlist.
 *
 * @param position nouvelle position (index à partir de 0) du song dans la playlist ; obligatoire et positive
 */
public record MoveSongRequest(@NotNull @Min(0) Integer position) {
}
