package fr.natixis.playlist_api.shuffle;


import fr.natixis.playlist_api.domain.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Évite deux chansons consécutives du même artiste.
 *
 * <p>Algorithme (glouton de type « réorganiser la chaîne ») : les chansons sont regroupées par
 * artiste dans des seaux rangés dans un max-heap trié selon le nombre de chansons restantes. À
 * chaque étape, on prend une chanson dans le seau le plus plein dont l'artiste diffère de la
 * chanson précédente. Ça réussit toujours quand l'artiste le plus fréquent a au plus ceil(n/2)
 * chansons. Sinon, les chansons restantes de cet artiste sont simplement mises à la fin (au mieux,
 * sans exception). Complexité : O(n log k), k = nombre d'artistes.
 *
 * <p>L'aléatoire vient d'un mélange initial et d'un tirage au sort pour départager les seaux de
 * même taille.
 */
@Component
public class SmartShuffleStrategy implements ShuffleStrategy {

    private final Random random;

    public SmartShuffleStrategy(Random random) {
        this.random = random;
    }

    @Override
    public ShuffleType type() {
        return ShuffleType.SMART;
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        List<Song> pool = new ArrayList<>(songs);
        Collections.shuffle(pool, random);

        Map<String, Bucket> buckets = new HashMap<>();
        for (Song song : pool) {
            buckets.computeIfAbsent(song.getArtist().toLowerCase(Locale.ROOT), Bucket::new).songs.add(song);
        }

        PriorityQueue<Bucket> heap = new PriorityQueue<>(
                Comparator.<Bucket>comparingInt(b -> -b.songs.size()).thenComparingInt(b -> b.tieBreaker));
        for (Bucket bucket : buckets.values()) {
            bucket.tieBreaker = random.nextInt();
            heap.add(bucket);
        }

        List<Song> result = new ArrayList<>(pool.size());
        String lastArtist = null;
        while (!heap.isEmpty()) {
            Bucket top = heap.poll();
            Bucket chosen = top;
            if (top.artist.equals(lastArtist)) {
                Bucket second = heap.poll();
                if (second != null) {
                    chosen = second;
                    heap.add(top);          // top n'a pas changé, il retourne dans le heap
                }
                // sinon : il ne reste que cet artiste, on n'a pas le choix (au mieux)
            }
            result.add(chosen.songs.poll());
            lastArtist = chosen.artist;
            if (!chosen.songs.isEmpty()) {
                chosen.tieBreaker = random.nextInt();   // sans risque : le seau est sorti du heap
                heap.add(chosen);
            }
        }
        return result;
    }

    private static final class Bucket {
        private final String artist;
        private final Deque<Song> songs = new ArrayDeque<>();
        private int tieBreaker;

        private Bucket(String artist) {
            this.artist = artist;
        }
    }
}
