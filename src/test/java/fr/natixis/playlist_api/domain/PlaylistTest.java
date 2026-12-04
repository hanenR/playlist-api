package fr.natixis.playlist_api.domain;

import fr.natixis.playlist_api.TestData;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlaylistTest {

    private final Song a = TestData.song(1, "A", "x", "rock");
    private final Song b = TestData.song(2, "B", "y", "pop");
    private final Song c = TestData.song(3, "C", "z", "jazz");

    @Test
    void songNormalizesFields() {
        Song song = new Song("  T ", " Art ", " ROCK ", 10, null);
        assertThat(song.getTitle()).isEqualTo("T");
        assertThat(song.getArtist()).isEqualTo("Art");
        assertThat(song.getGenre()).isEqualTo("rock");
        assertThat(song.getDurationSeconds()).isEqualTo(10);
        assertThat(song.getReleaseYear()).isNull();
    }

    @Test
    void insertKeepsContiguousPositions() {
        Playlist p = TestData.playlist(1, "p", a, c);
        p.insertSong(b, 1);

        assertThat(p.songsInOrder()).containsExactly(a, b, c);
        assertThat(p.getEntries()).extracting(PlaylistEntry::getPosition).containsExactly(0, 1, 2);
        assertThat(p.size()).isEqualTo(3);
        assertThat(p.containsSong(2L)).isTrue();
        assertThat(p.containsSong(9L)).isFalse();
    }

    @Test
    void removeSong() {
        Playlist p = TestData.playlist(1, "p", a, b, c);
        assertThat(p.removeSong(2L)).isTrue();
        assertThat(p.removeSong(2L)).isFalse();
        assertThat(p.getEntries()).extracting(PlaylistEntry::getPosition).containsExactly(0, 1);
    }

    @Test
    void moveSong() {
        Playlist p = TestData.playlist(1, "p", a, b, c);
        p.moveSong(3L, 0);
        assertThat(p.songsInOrder()).containsExactly(c, a, b);
        assertThatThrownBy(() -> p.moveSong(99L, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void applyOrderAndRename() {
        Playlist p = TestData.playlist(1, "p", a, b, c);
        p.applyOrder(List.of(3L, 1L, 2L));
        assertThat(p.songsInOrder()).containsExactly(c, a, b);

        p.rename("new", "desc");
        assertThat(p.getName()).isEqualTo("new");
        assertThat(p.getDescription()).isEqualTo("desc");
        assertThat(p.getCreatedAt()).isNotNull();
        assertThat(p.getUpdatedAt()).isNotNull();
        assertThat(p.getEntries().get(0).getSong()).isEqualTo(c);
        assertThat(p.getEntries().get(0).getPlaylist()).isSameAs(p);
    }
}
