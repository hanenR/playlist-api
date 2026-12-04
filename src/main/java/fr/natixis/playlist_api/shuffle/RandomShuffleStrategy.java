package fr.natixis.playlist_api.shuffle;


import fr.natixis.playlist_api.domain.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Mélange de Fisher-Yates (celui qu'implémente {@link Collections#shuffle}) : O(n), uniforme. */
@Component
public class RandomShuffleStrategy implements ShuffleStrategy {

    private final Random random;

    public RandomShuffleStrategy(Random random) {
        this.random = random;
    }

    @Override
    public ShuffleType type() {
        return ShuffleType.RANDOM;
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        List<Song> result = new ArrayList<>(songs);
        Collections.shuffle(result, random);
        return result;
    }
}
