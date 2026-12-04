package fr.natixis.playlist_api;

import fr.natixis.playlist_api.domain.Playlist;
import fr.natixis.playlist_api.domain.Song;
import org.springframework.test.util.ReflectionTestUtils;

public final class TestData {

    private TestData() {
    }

    public static Song song(long id, String title, String artist, String genre) {
        Song song = new Song(title, artist, genre, 200, 2020);
        ReflectionTestUtils.setField(song, "id", id);
        return song;
    }

    public static Playlist playlist(long id, String name, Song... songs) {
        Playlist playlist = new Playlist(name, null);
        ReflectionTestUtils.setField(playlist, "id", id);
        for (Song song : songs) {
            playlist.insertSong(song, playlist.size());
        }
        return playlist;
    }
}
