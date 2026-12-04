package fr.natixis.playlist_api.service;

import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.mapper.Mappers;
import fr.natixis.playlist_api.dto.song.SongRequest;
import fr.natixis.playlist_api.dto.song.SongResponse;
import fr.natixis.playlist_api.exception.ConflictException;
import fr.natixis.playlist_api.exception.NotFoundException;
import fr.natixis.playlist_api.repository.PlaylistEntryRepository;
import fr.natixis.playlist_api.repository.SongRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class SongService {

    private final SongRepository songs;
    private final PlaylistEntryRepository entries;

    public SongService(SongRepository songs, PlaylistEntryRepository entries) {
        this.songs = songs;
        this.entries = entries;
    }

    @Transactional
    public SongResponse create(SongRequest request) {
        Song song = new Song(request.title(), request.artist(), request.genre(),
                request.durationSeconds(), request.releaseYear());
        return Mappers.toResponse(songs.save(song));
    }

    @Transactional(readOnly = true)
    public SongResponse get(Long id) {
        return Mappers.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public Page<SongResponse> search(String genre, String artist, Pageable pageable) {
        String genreFilter = genre == null ? "" : genre.trim().toLowerCase(Locale.ROOT);
        String artistPattern = artist == null || artist.isBlank() ? "%" : "%" + artist.trim().toLowerCase(Locale.ROOT) + "%";
        return songs.search(genreFilter, artistPattern, pageable).map(Mappers::toResponse);
    }

    @Transactional
    public SongResponse update(Long id, SongRequest request) {
        Song song = find(id);
        song.update(request.title(), request.artist(), request.genre(), request.durationSeconds(), request.releaseYear());
        return Mappers.toResponse(song);
    }

    @Transactional
    public void delete(Long id) {
        Song song = find(id);
        if (entries.existsBySongId(id)) {
            throw new ConflictException("Song " + id + " is used by at least one playlist and cannot be deleted");
        }
        songs.delete(song);
    }

    private Song find(Long id) {
        return songs.findById(id).orElseThrow(() -> new NotFoundException("Song " + id + " not found"));
    }
}
