package fr.natixis.playlist_api.dto.playlist;



import fr.natixis.playlist_api.dto.song.SongResponse;
import fr.natixis.playlist_api.shuffle.ShuffleType;

import java.util.List;

/**
 * Réponse à une demande shuffle d'une playlist.
 *
 * @param strategy stratégie de mélange utilisée
 * @param applied  {@code true} si le nouvel ordre a été enregistré dans la playlist,
 *                 {@code false} s'il s'agit d'un simple aperçu
 * @param songs    chansons dans l'ordre obtenu après mélange
 */
public record ShuffleResponse(ShuffleType strategy, boolean applied, List<SongResponse> songs) {
}
