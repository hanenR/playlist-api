package fr.natixis.playlist_api.player;


import fr.natixis.playlist_api.domain.Song;

/**
 * Copie immuable des données d'une song dont le lecteur a besoin .
 * Elle peut être partagée entre threads sans risque et ne dépend pas de la base de données.
 */
public record SongInfo(Long id, String title, String artist, String genre, int durationSeconds) {

    public static SongInfo from(Song song) {
        return new SongInfo(song.getId(), song.getTitle(), song.getArtist(), song.getGenre(), song.getDurationSeconds());
    }
}
