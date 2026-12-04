package fr.natixis.playlist_api.shuffle;


import fr.natixis.playlist_api.domain.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Répartit chaque genre de façon régulière sur toute la liste (proportionnellement à sa taille).
 *
 * <p>Algorithme : on mélange d'abord les chansons de chaque genre, puis la i-ème chanson d'un genre
 * de c chansons reçoit la clé de tri {@code (i + u) / c}, avec u aléatoire dans [0,1). En triant
 * toutes les chansons selon cette clé, les genres s'entrelacent : chaque genre est « étiré » sur
 * [0,1). Propriété démontrable : dans n'importe quel préfixe de k chansons, le nombre de chansons
 * du genre g s'écarte de k * c_g / n de moins de 1 + G * c_g / n (G = nombre de genres).
 * Complexité : O(n log n).
 */
@Component
public class GenreBalancedShuffleStrategy implements ShuffleStrategy {

    private final Random random;

    public GenreBalancedShuffleStrategy(Random random) {
        this.random = random;
    }

    @Override
    public ShuffleType type() {
        return ShuffleType.GENRE_BALANCED;
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        Map<String, List<Song>> byGenre = new LinkedHashMap<>();
        for (Song song : songs) {
            byGenre.computeIfAbsent(song.getGenre().toLowerCase(Locale.ROOT), g -> new ArrayList<>()).add(song);
        }

        List<Keyed> keyed = new ArrayList<>(songs.size());
        for (List<Song> group : byGenre.values()) {
            Collections.shuffle(group, random);
            int count = group.size();
            for (int i = 0; i < count; i++) {
                keyed.add(new Keyed((i + random.nextDouble()) / count, group.get(i)));
            }
        }
        keyed.sort(Comparator.comparingDouble(Keyed::key));
        return keyed.stream().map(Keyed::song).toList();
    }

    private record Keyed(double key, Song song) {
    }
}
