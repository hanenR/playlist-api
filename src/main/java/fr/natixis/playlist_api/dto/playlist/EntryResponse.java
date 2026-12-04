package fr.natixis.playlist_api.dto.playlist;

import fr.natixis.playlist_api.dto.song.SongResponse;
/**
 * Représentation d'une entrée d'une playlist dans les réponses de l'API.
 *
 * @param position position de la chanson dans la playlist
 * @param song     chanson associée à cette position
 */
public record EntryResponse(int position, SongResponse song) {
}
