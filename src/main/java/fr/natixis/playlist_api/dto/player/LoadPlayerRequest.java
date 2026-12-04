package fr.natixis.playlist_api.dto.player;


import fr.natixis.playlist_api.shuffle.ShuffleType;
import jakarta.validation.constraints.NotNull;

/**
 * Requête de chargement d'une playlist dans le lecteur.
 *
 * @param playlistId      identifiant de la playlist à charger (obligatoire)
 * @param shuffleStrategy stratégie de lecture aléatoire à appliquer (optionnelle)
 */
public record LoadPlayerRequest(@NotNull Long playlistId, ShuffleType shuffleStrategy) {
}
