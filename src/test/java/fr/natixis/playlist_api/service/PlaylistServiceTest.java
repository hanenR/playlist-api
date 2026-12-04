package fr.natixis.playlist_api.service;

import fr.natixis.playlist_api.TestData;
import fr.natixis.playlist_api.domain.Playlist;
import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.dto.playlist.AddSongRequest;
import fr.natixis.playlist_api.dto.playlist.PlaylistRequest;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.dto.playlist.ShuffleResponse;
import fr.natixis.playlist_api.exception.ConflictException;
import fr.natixis.playlist_api.exception.InvalidRequestException;
import fr.natixis.playlist_api.exception.NotFoundException;
import fr.natixis.playlist_api.repository.PlaylistRepository;
import fr.natixis.playlist_api.repository.SongRepository;
import fr.natixis.playlist_api.shuffle.ShuffleStrategy;
import fr.natixis.playlist_api.shuffle.ShuffleStrategyRegistry;
import fr.natixis.playlist_api.shuffle.ShuffleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PlaylistServiceTest {

    @Mock PlaylistRepository playlists;
    @Mock SongRepository songs;
    @Mock ShuffleStrategyRegistry shuffles;
    @Mock RecommendationService recommendations;

    PlaylistService service;

    Song a = TestData.song(1, "A", "x", "rock");
    Song b = TestData.song(2, "B", "y", "pop");
    Song c = TestData.song(3, "C", "z", "jazz");
    Playlist playlist;

    @BeforeEach
    void setUp() {
        service = new PlaylistService(playlists, songs, shuffles, recommendations);
        playlist = TestData.playlist(10, "mine", a, b);
        when(playlists.findWithEntriesById(10L)).thenReturn(Optional.of(playlist));
        when(playlists.save(any(Playlist.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void createTrimsAndRejectsDuplicates() {
        PlaylistResponse created = service.create(new PlaylistRequest(" new ", "  "));
        assertThat(created.name()).isEqualTo("new");
        assertThat(created.description()).isNull();

        when(playlists.existsByNameIgnoreCase("dup")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new PlaylistRequest("dup", null))).isInstanceOf(ConflictException.class);
    }

    @Test
    void getUpdateDelete() {
        assertThat(service.get(10L).songCount()).isEqualTo(2);
        assertThatThrownBy(() -> service.get(99L)).isInstanceOf(NotFoundException.class);

        assertThat(service.update(10L, new PlaylistRequest("renamed", " d ")).description()).isEqualTo("d");
        when(playlists.existsByNameIgnoreCaseAndIdNot("taken", 10L)).thenReturn(true);
        assertThatThrownBy(() -> service.update(10L, new PlaylistRequest("taken", null)))
                .isInstanceOf(ConflictException.class);

        service.delete(10L);
        verify(playlists).delete(playlist);
    }

    @Test
    void addSong() {
        when(songs.findById(3L)).thenReturn(Optional.of(c));
        PlaylistResponse response = service.addSong(10L, new AddSongRequest(3L, 0));
        assertThat(response.songs().get(0).song().id()).isEqualTo(3L);

        assertThatThrownBy(() -> service.addSong(10L, new AddSongRequest(3L, null))).isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> service.addSong(10L, new AddSongRequest(99L, null))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void addSongInvalidPosition() {
        when(songs.findById(3L)).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> service.addSong(10L, new AddSongRequest(3L, 5))).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void addSongAtEnd() {
        when(songs.findById(3L)).thenReturn(Optional.of(c));
        assertThat(service.addSong(10L, new AddSongRequest(3L, null)).songs()).hasSize(3);
    }

    @Test
    void removeSong() {
        service.removeSong(10L, 1L);
        assertThat(playlist.size()).isEqualTo(1);
        assertThatThrownBy(() -> service.removeSong(10L, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void moveSong() {
        assertThat(service.moveSong(10L, 2L, 0).songs().get(0).song().id()).isEqualTo(2L);
        assertThatThrownBy(() -> service.moveSong(10L, 9L, 0)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.moveSong(10L, 1L, 2)).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void reorder() {
        assertThat(service.reorder(10L, List.of(2L, 1L)).songs().get(0).song().id()).isEqualTo(2L);
        assertThatThrownBy(() -> service.reorder(10L, List.of(1L))).isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> service.reorder(10L, List.of(1L, 1L))).isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> service.reorder(10L, List.of(1L, 3L))).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void shuffleAppliedOrPreview() {
        ShuffleStrategy strategy = new ShuffleStrategy() {
            public ShuffleType type() {
                return ShuffleType.RANDOM;
            }

            public List<Song> shuffle(List<Song> input) {
                return List.of(b, a);
            }
        };
        when(shuffles.get(ShuffleType.RANDOM)).thenReturn(strategy);

        ShuffleResponse preview = service.shuffle(10L, ShuffleType.RANDOM, false);
        assertThat(preview.applied()).isFalse();
        assertThat(playlist.songsInOrder()).containsExactly(a, b);

        ShuffleResponse applied = service.shuffle(10L, ShuffleType.RANDOM, true);
        assertThat(applied.songs()).extracting(s -> s.id()).containsExactly(2L, 1L);
        assertThat(playlist.songsInOrder()).containsExactly(b, a);
        assertThat(service.songsInOrder(10L)).containsExactly(b, a);
    }

    @Test
    void createWithSongsAddsSeedsAndRecommendations() {
        when(songs.findAllById(any())).thenReturn(List.of(a, b));
        when(recommendations.recommendSongs(anyList(), eq(2))).thenReturn(List.of(b, c));

        PlaylistResponse response = service.createWithSongs(new PlaylistRequest("quick", null), List.of(1L, 2L, 1L), 2);
        assertThat(response.songs()).extracting(s -> s.song().id()).containsExactly(1L, 2L, 3L);
    }

    @Test
    void createWithSongsUnknownSeed() {
        when(songs.findAllById(any())).thenReturn(List.of(a));
        assertThatThrownBy(() -> service.createWithSongs(new PlaylistRequest("q", null), List.of(1L, 2L), 0))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createWithSongsNoRecommendations() {
        when(songs.findAllById(any())).thenReturn(List.of(a));
        assertThat(service.createWithSongs(new PlaylistRequest("q2", null), List.of(1L), 0)
                .songCount()).isEqualTo(1);
    }
}
