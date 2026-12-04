package fr.natixis.playlist_api.recommendation;



import fr.natixis.playlist_api.domain.Song;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Analyse d'une playlist : répartition des genres (la somme des parts fait 1) et artistes présents. */
public record PlaylistProfile(Map<String, Double> genreShare, Set<String> artists, int size) {

    public static PlaylistProfile of(List<Song> songs) {
        Map<String, Double> shares = new HashMap<>();
        Set<String> artists = new HashSet<>();
        for (Song song : songs) {
            shares.merge(song.getGenre().toLowerCase(Locale.ROOT), 1.0, Double::sum);
            artists.add(song.getArtist().toLowerCase(Locale.ROOT));
        }
        int size = songs.size();
        shares.replaceAll((genre, count) -> count / size);
        return new PlaylistProfile(Map.copyOf(shares), Set.copyOf(artists), size);
    }
}
