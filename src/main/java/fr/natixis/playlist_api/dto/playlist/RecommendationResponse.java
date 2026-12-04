package fr.natixis.playlist_api.dto.playlist;

import fr.natixis.playlist_api.dto.song.SongResponse;

import java.util.List;
/**
 * Réponse renvoyée par l'API pour une chanson recommandée.
 *
 * @param song    la chanson recommandée
 * @param score   le score de pertinence calculé par les règles de recommandation
 * @param reasons les raisons expliquant pourquoi la chanson est recommandée
 */
public record RecommendationResponse(SongResponse song, double score, List<String> reasons) {
}
