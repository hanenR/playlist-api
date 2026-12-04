package fr.natixis.playlist_api.recommendation;



import fr.natixis.playlist_api.domain.Song;

import java.util.List;

public record Recommendation(Song song, double score, List<String> reasons) {
}
