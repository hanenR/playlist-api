package fr.natixis.playlist_api.dto.player;


import fr.natixis.playlist_api.player.RepeatMode;
import jakarta.validation.constraints.NotNull;
/**
 * Requête de changement du mode de répétition du lecteur.
 *
 * @param repeat mode de répétition à appliquer (obligatoire)
 */
public record RepeatModeRequest(@NotNull RepeatMode repeat) {
}
