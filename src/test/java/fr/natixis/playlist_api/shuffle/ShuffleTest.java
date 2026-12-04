package fr.natixis.playlist_api.shuffle;

import fr.natixis.playlist_api.TestData;
import fr.natixis.playlist_api.domain.Song;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShuffleTest {

    private final List<Song> songs = List.of(
            TestData.song(1, "a", "x", "rock"),
            TestData.song(2, "b", "x", "rock"),
            TestData.song(3, "c", "y", "pop"),
            TestData.song(4, "d", "y", "pop"),
            TestData.song(5, "e", "z", "jazz"),
            TestData.song(6, "f", "z", "jazz"));

    @Test
    void randomKeepsSongsAndInput() {
        List<Song> copy = new ArrayList<>(songs);
        RandomShuffleStrategy strategy = new RandomShuffleStrategy(new Random(1));
        assertThat(strategy.type()).isEqualTo(ShuffleType.RANDOM);
        assertThat(strategy.shuffle(songs)).containsExactlyInAnyOrderElementsOf(songs);
        assertThat(songs).isEqualTo(copy);
    }

    @Test
    void smartAvoidsConsecutiveSameArtist() {
        SmartShuffleStrategy strategy = new SmartShuffleStrategy(new Random(2));
        assertThat(strategy.type()).isEqualTo(ShuffleType.SMART);
        for (int i = 0; i < 20; i++) {
            List<Song> result = strategy.shuffle(songs);
            assertThat(result).containsExactlyInAnyOrderElementsOf(songs);
            for (int j = 1; j < result.size(); j++) {
                assertThat(result.get(j).getArtist()).isNotEqualTo(result.get(j - 1).getArtist());
            }
        }
    }

    @Test
    void smartHandlesSingleArtist() {
        List<Song> same = List.of(TestData.song(1, "a", "x", "rock"), TestData.song(2, "b", "x", "rock"));
        assertThat(new SmartShuffleStrategy(new Random(3)).shuffle(same)).containsExactlyInAnyOrderElementsOf(same);
        assertThat(new SmartShuffleStrategy(new Random(3)).shuffle(List.of())).isEmpty();
    }

    @Test
    void genreBalancedKeepsSongs() {
        GenreBalancedShuffleStrategy strategy = new GenreBalancedShuffleStrategy(new Random(4));
        assertThat(strategy.type()).isEqualTo(ShuffleType.GENRE_BALANCED);
        List<Song> result = strategy.shuffle(songs);
        assertThat(result).containsExactlyInAnyOrderElementsOf(songs);
    }

    @Test
    void registry() {
        ShuffleStrategyRegistry registry = new ShuffleStrategyRegistry(
                List.of(new RandomShuffleStrategy(new Random())));
        assertThat(registry.get(ShuffleType.RANDOM)).isInstanceOf(RandomShuffleStrategy.class);
        assertThatThrownBy(() -> registry.get(ShuffleType.SMART)).isInstanceOf(IllegalStateException.class);
    }
}
