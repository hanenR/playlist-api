package fr.natixis.playlist_api.dto.workflow;


import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.player.PlayerState;
/**
 * Réponse du démarrage rapide d'une playlist.
 *
 * @param playlist la playlist créée
 * @param player   l'état du lecteur après le chargement de la playlist
 */
public record QuickStartResponse(PlaylistResponse playlist, PlayerState player) {
}
