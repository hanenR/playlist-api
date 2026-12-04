package fr.natixis.playlist_api.service;


import fr.natixis.playlist_api.domain.Playlist;
import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.dto.playlist.AddSongRequest;
import fr.natixis.playlist_api.mapper.Mappers;
import fr.natixis.playlist_api.dto.playlist.PlaylistRequest;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.dto.playlist.PlaylistSummary;
import fr.natixis.playlist_api.dto.playlist.ShuffleResponse;
import fr.natixis.playlist_api.exception.ConflictException;
import fr.natixis.playlist_api.exception.InvalidRequestException;
import fr.natixis.playlist_api.exception.NotFoundException;
import fr.natixis.playlist_api.repository.PlaylistRepository;
import fr.natixis.playlist_api.repository.SongRepository;
import fr.natixis.playlist_api.shuffle.ShuffleStrategyRegistry;
import fr.natixis.playlist_api.shuffle.ShuffleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Cas d'usage des playlists : création, lecture, modification, suppression, gestion des song,
 * mélange et création rapide.
 *
 * <p>Chaque méthode publique est une transaction. Les entités ne sortent jamais de cette classe :
 * on renvoie des DTO.
 */
@Service
public class PlaylistService {

    private final PlaylistRepository playlists;
    private final SongRepository songs;
    private final ShuffleStrategyRegistry shuffles;
    private final RecommendationService recommendations;

    public PlaylistService(PlaylistRepository playlists, SongRepository songs,
                           ShuffleStrategyRegistry shuffles, RecommendationService recommendations) {
        this.playlists = playlists;
        this.songs = songs;
        this.shuffles = shuffles;
        this.recommendations = recommendations;
    }


    // ---------------------------------------------------------------- CRUD (création, lecture, modification, suppression)

    @Transactional
    public PlaylistResponse create(PlaylistRequest request) {
        return Mappers.toResponse(createEntity(request));
    }

    @Transactional(readOnly = true)
    public Page<PlaylistSummary> list(Pageable pageable) {
        return playlists.findSummaries(pageable);
    }

    @Transactional(readOnly = true)
    public PlaylistResponse get(Long id) {
        return Mappers.toResponse(load(id));
    }

    @Transactional
    public PlaylistResponse update(Long id, PlaylistRequest request) {
        Playlist playlist = load(id);
        String name = request.name().trim();
        if (playlists.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("A playlist named '" + name + "' already exists");
        }
        playlist.rename(name, clean(request.description()));
        playlists.flush();
        return Mappers.toResponse(playlist);
    }

    @Transactional
    public void delete(Long id) {
        playlists.delete(load(id));
    }

    // ------------------------------------------------------ contenu et ordre

    @Transactional
    public PlaylistResponse addSong(Long playlistId, AddSongRequest request) {
        Playlist playlist = load(playlistId);
        Song song = songs.findById(request.songId())
                .orElseThrow(() -> new NotFoundException("Song " + request.songId() + " not found"));
        if (playlist.containsSong(song.getId())) {
            throw new ConflictException("Song " + song.getId() + " is already in playlist " + playlistId);
        }
        int position = request.position() == null ? playlist.size() : request.position();
        if (position > playlist.size()) {
            throw new InvalidRequestException("position must be between 0 and " + playlist.size());
        }
        playlist.insertSong(song, position);
        playlists.flush();      // remonte ici les conflits de verrou optimiste / violations de contraintes
        return Mappers.toResponse(playlist);
    }

    @Transactional
    public void removeSong(Long playlistId, Long songId) {
        Playlist playlist = load(playlistId);
        if (!playlist.removeSong(songId)) {
            throw new NotFoundException("Song " + songId + " is not in playlist " + playlistId);
        }
        playlists.flush();
    }

    @Transactional
    public PlaylistResponse moveSong(Long playlistId, Long songId, int newPosition) {
        Playlist playlist = load(playlistId);
        if (!playlist.containsSong(songId)) {
            throw new NotFoundException("Song " + songId + " is not in playlist " + playlistId);
        }
        if (newPosition >= playlist.size()) {
            throw new InvalidRequestException("position must be between 0 and " + (playlist.size() - 1));
        }
        playlist.moveSong(songId, newPosition);
        playlists.flush();
        return Mappers.toResponse(playlist);
    }

    @Transactional
    public PlaylistResponse reorder(Long playlistId, List<Long> songIds) {
        Playlist playlist = load(playlistId);
        requirePermutation(playlist, songIds);
        playlist.applyOrder(songIds);
        playlists.flush();
        return Mappers.toResponse(playlist);
    }

    // ------------------------------------------------------------- mélange

    /**
     * Mélange avec la stratégie choisie à l'exécution. La playlist n'est modifiée que si
     * {@code apply} vaut true ; sinon, le nouvel ordre est simplement renvoyé.
     */
    @Transactional
    public ShuffleResponse shuffle(Long playlistId, ShuffleType type, boolean apply) {
        Playlist playlist = load(playlistId);
        List<Song> shuffled = shuffles.get(type).shuffle(playlist.songsInOrder());
        if (apply) {
            playlist.applyOrder(shuffled.stream().map(Song::getId).toList());
            playlists.flush();
        }
        return new ShuffleResponse(type, apply, shuffled.stream().map(Mappers::toResponse).toList());
    }

    // -------------------------------------------------- utilisé par les autres services

    /** Chansons dans l'ordre de la playlist. Song n'a pas d'association lazy, donc c'est sûr une fois détaché. */
    @Transactional(readOnly = true)
    public List<Song> songsInOrder(Long playlistId) {
        return load(playlistId).songsInOrder();
    }

    /**
     * Première étape du workflow de démarrage rapide : crée la playlist, ajoute les chansons de
     * départ et la complète avec des recommandations. Tout est atomique : en cas d'échec, toute la
     * création est annulée.
     */
    @Transactional
    public PlaylistResponse createWithSongs(PlaylistRequest request, List<Long> seedSongIds, int recommendationCount) {
        Playlist playlist = createEntity(request);

        Set<Long> seedIds = new LinkedHashSet<>(seedSongIds);          // ignore les doublons, garde l'ordre
        Map<Long, Song> found = songs.findAllById(seedIds).stream()
                .collect(Collectors.toMap(Song::getId, Function.identity()));
        for (Long id : seedIds) {
            Song song = found.get(id);
            if (song == null) {
                throw new NotFoundException("Song " + id + " not found");
            }
            playlist.insertSong(song, playlist.size());
        }

        if (recommendationCount > 0) {
            Set<Long> present = new HashSet<>(seedIds);
            recommendations.recommendSongs(playlist.songsInOrder(), recommendationCount).stream()
                    .filter(song -> present.add(song.getId()))
                    .forEach(song -> playlist.insertSong(song, playlist.size()));
        }
        playlists.flush();
        return Mappers.toResponse(playlist);
    }

    // ------------------------------------------------------------- méthodes utilitaires

    private Playlist createEntity(PlaylistRequest request) {
        String name = request.name().trim();
        if (playlists.existsByNameIgnoreCase(name)) {
            throw new ConflictException("A playlist named '" + name + "' already exists");
        }
        return playlists.save(new Playlist(name, clean(request.description())));
    }

    private Playlist load(Long id) {
        return playlists.findWithEntriesById(id)
                .orElseThrow(() -> new NotFoundException("Playlist " + id + " not found"));
    }

    private static void requirePermutation(Playlist playlist, List<Long> songIds) {
        Set<Long> current = playlist.songsInOrder().stream().map(Song::getId).collect(Collectors.toSet());
        Set<Long> requested = new HashSet<>(songIds);
        if (songIds.size() != current.size() || requested.size() != songIds.size() || !requested.equals(current)) {
            throw new InvalidRequestException(
                    "songIds must contain each song of the playlist exactly once (expected " + current.size() + " ids)");
        }
    }

    private static String clean(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }
}
