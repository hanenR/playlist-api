package fr.natixis.playlist_api.mapper;



import fr.natixis.playlist_api.domain.Playlist;
import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.dto.playlist.EntryResponse;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.dto.song.SongResponse;

import java.util.List;

/** Conversion des entités en DTO. Les entités ne sortent jamais de la couche service. */
public final class Mappers {

    private Mappers() {
    }

    public static SongResponse toResponse(Song song) {
        return new SongResponse(song.getId(), song.getTitle(), song.getArtist(), song.getGenre(),
                song.getDurationSeconds(), song.getReleaseYear());
    }

    /** Les entrées de la playlist doivent être initialisées (appeler dans une transaction). */
    public static PlaylistResponse toResponse(Playlist playlist) {
        List<EntryResponse> entries = playlist.getEntries().stream()
                .map(e -> new EntryResponse(e.getPosition(), toResponse(e.getSong())))
                .toList();
        long totalDuration = entries.stream().mapToLong(e -> e.song().durationSeconds()).sum();
        return new PlaylistResponse(playlist.getId(), playlist.getName(), playlist.getDescription(),
                playlist.getCreatedAt(), playlist.getUpdatedAt(), entries.size(), totalDuration, entries);
    }
}
