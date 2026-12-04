package fr.natixis.playlist_api.service;

import fr.natixis.playlist_api.TestData;
import fr.natixis.playlist_api.domain.Playlist;
import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.dto.playlist.RecommendationResponse;
import fr.natixis.playlist_api.dto.song.SongRequest;
import fr.natixis.playlist_api.dto.song.SongResponse;
import fr.natixis.playlist_api.exception.ConflictException;
import fr.natixis.playlist_api.exception.NotFoundException;
import fr.natixis.playlist_api.export.CsvPlaylistExporter;
import fr.natixis.playlist_api.export.ExporterRegistry;
import fr.natixis.playlist_api.player.MusicPlayer;
import fr.natixis.playlist_api.player.PlayerState;
import fr.natixis.playlist_api.recommendation.ArtistAffinityRule;
import fr.natixis.playlist_api.recommendation.GenreMatchRule;
import fr.natixis.playlist_api.recommendation.Recommender;
import fr.natixis.playlist_api.repository.PlaylistEntryRepository;
import fr.natixis.playlist_api.repository.PlaylistRepository;
import fr.natixis.playlist_api.repository.SongRepository;
import fr.natixis.playlist_api.shuffle.RandomShuffleStrategy;
import fr.natixis.playlist_api.shuffle.ShuffleStrategyRegistry;
import fr.natixis.playlist_api.shuffle.ShuffleType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OtherServicesTest {

    @Mock SongRepository songs;
    @Mock PlaylistEntryRepository entries;
    @Mock PlaylistRepository playlists;

    Song a = TestData.song(1, "A", "Queen", "rock");
    Song b = TestData.song(2, "B", "Queen", "rock");
    Song c = TestData.song(3, "C", "Other", "pop");

    SongRequest request = new SongRequest(" T ", "Art", "ROCK", 100, 2000);

    @Test
    void songCrud() {
        SongService service = new SongService(songs, entries);
        when(songs.save(any(Song.class))).thenAnswer(i -> i.getArgument(0));
        when(songs.findById(1L)).thenReturn(Optional.of(a));
        when(songs.findById(2L)).thenReturn(Optional.of(b));

        assertThat(service.create(request).genre()).isEqualTo("rock");
        assertThat(service.get(1L).title()).isEqualTo("A");
        assertThat(service.update(1L, request).title()).isEqualTo("T");
        assertThatThrownBy(() -> service.get(9L)).isInstanceOf(NotFoundException.class);

        service.delete(1L);
        verify(songs).delete(a);

        when(entries.existsBySongId(2L)).thenReturn(true);
        assertThatThrownBy(() -> service.delete(2L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void songSearchNormalizesFilters() {
        SongService service = new SongService(songs, entries);
        PageRequest page = PageRequest.of(0, 5);
        when(songs.search("rock", "%que%", page)).thenReturn(new PageImpl<>(List.of(a)));
        when(songs.search("", "%", page)).thenReturn(new PageImpl<>(List.of(a, b)));

        Page<SongResponse> filtered = service.search(" ROCK ", " Que ", page);
        assertThat(filtered.getContent()).hasSize(1);
        assertThat(service.search(null, " ", page).getContent()).hasSize(2);
        assertThat(service.search(null, null, page).getContent()).hasSize(2);
    }

    @Test
    void recommendationService() {
        Recommender recommender = new Recommender(List.of(new GenreMatchRule(), new ArtistAffinityRule()));
        RecommendationService service = new RecommendationService(playlists, songs, recommender);
        Playlist playlist = TestData.playlist(10, "p", a);
        when(playlists.findWithEntriesById(10L)).thenReturn(Optional.of(playlist));
        when(songs.findAll()).thenReturn(List.of(a, b, c));

        List<RecommendationResponse> result = service.forPlaylist(10L, 5);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).song().id()).isEqualTo(2L);
        assertThat(service.recommendSongs(List.of(a), 5)).containsExactly(b);
        assertThatThrownBy(() -> service.forPlaylist(99L, 5)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void playerServiceLoadsWithAndWithoutShuffle() {
        PlaylistService playlistService = org.mockito.Mockito.mock(PlaylistService.class);
        when(playlistService.songsInOrder(10L)).thenReturn(List.of(a, b, c));
        PlayerService service = new PlayerService(playlistService,
                new ShuffleStrategyRegistry(List.of(new RandomShuffleStrategy(new Random(1)))), new MusicPlayer());

        PlayerState plain = service.load(10L, null);
        assertThat(plain.queue()).extracting(s -> s.id()).containsExactly(1L, 2L, 3L);
        PlayerState shuffled = service.load(10L, ShuffleType.RANDOM);
        assertThat(shuffled.queueSize()).isEqualTo(3);
    }

    @Test
    void exportService() {
        PlaylistService playlistService = org.mockito.Mockito.mock(PlaylistService.class);
        PlaylistResponse response = fr.natixis.playlist_api.mapper.Mappers.toResponse(TestData.playlist(10, "My list/1", a));
        when(playlistService.get(10L)).thenReturn(response);
        ExportService service = new ExportService(playlistService, new ExporterRegistry(List.of(new CsvPlaylistExporter())));

        ExportService.ExportResult result = service.export(10L, "csv");
        assertThat(result.filename()).isEqualTo("My_list_1.csv");
        assertThat(result.contentType()).isEqualTo("text/csv");
        assertThat(result.content()).contains("A");
        assertThat(service.formats()).containsExactly("csv");
    }
}
