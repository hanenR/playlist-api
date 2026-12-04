package fr.natixis.playlist_api.service;

import fr.natixis.playlist_api.domain.Playlist;
import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.mapper.Mappers;
import fr.natixis.playlist_api.dto.playlist.RecommendationResponse;
import fr.natixis.playlist_api.exception.NotFoundException;
import fr.natixis.playlist_api.recommendation.Recommendation;
import fr.natixis.playlist_api.recommendation.Recommender;
import fr.natixis.playlist_api.repository.PlaylistRepository;
import fr.natixis.playlist_api.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecommendationService {

    private final PlaylistRepository playlists;
    private final SongRepository songs;
    private final Recommender recommender;

    public RecommendationService(PlaylistRepository playlists, SongRepository songs, Recommender recommender) {
        this.playlists = playlists;
        this.songs = songs;
        this.recommender = recommender;
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> forPlaylist(Long playlistId, int limit) {
        Playlist playlist = playlists.findWithEntriesById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist " + playlistId + " not found"));
        return recommend(playlist.songsInOrder(), limit).stream()
                .map(r -> new RecommendationResponse(Mappers.toResponse(r.song()), round(r.score()), r.reasons()))
                .toList();
    }

    /** Utilisé par le workflow : chansons à ajouter à une playlist actuellement composée de {@code current}. */
    @Transactional(readOnly = true)
    public List<Song> recommendSongs(List<Song> current, int limit) {
        return recommend(current, limit).stream().map(Recommendation::song).toList();
    }

    private List<Recommendation> recommend(List<Song> current, int limit) {
        return recommender.recommend(current, songs.findAll(), limit);
    }

    private static double round(double score) {
        return Math.round(score * 1000.0) / 1000.0;
    }
}
