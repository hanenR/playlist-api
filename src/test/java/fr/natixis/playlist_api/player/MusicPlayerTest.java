package fr.natixis.playlist_api.player;

import fr.natixis.playlist_api.TestData;
import fr.natixis.playlist_api.exception.InvalidPlayerStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MusicPlayerTest {

    private MusicPlayer player;

    @BeforeEach
    void setUp() {
        player = new MusicPlayer();
    }

    private void loadTwo() {
        player.load(5L, List.of(
                SongInfo.from(TestData.song(1, "A", "x", "rock")),
                SongInfo.from(TestData.song(2, "B", "y", "pop"))));
    }

    @Test
    void emptyPlayerRejectsActions() {
        assertThatThrownBy(player::play).isInstanceOf(InvalidPlayerStateException.class);
        assertThatThrownBy(player::next).isInstanceOf(InvalidPlayerStateException.class);
        assertThatThrownBy(player::previous).isInstanceOf(InvalidPlayerStateException.class);
        assertThatThrownBy(player::pause).isInstanceOf(InvalidPlayerStateException.class);
        PlayerState state = player.getState();
        assertThat(state.currentSong()).isNull();
        assertThat(state.status()).isEqualTo(PlayerStatus.STOPPED);
    }

    @Test
    void loadPlayPauseStop() {
        loadTwo();
        PlayerState state = player.getState();
        assertThat(state.playlistId()).isEqualTo(5L);
        assertThat(state.queueSize()).isEqualTo(2);
        assertThat(state.currentSong().title()).isEqualTo("A");

        assertThat(player.play().status()).isEqualTo(PlayerStatus.PLAYING);
        assertThat(player.pause().status()).isEqualTo(PlayerStatus.PAUSED);
        assertThatThrownBy(player::pause).isInstanceOf(InvalidPlayerStateException.class);
        player.play();
        player.next();
        PlayerState stopped = player.stop();
        assertThat(stopped.status()).isEqualTo(PlayerStatus.STOPPED);
        assertThat(stopped.index()).isZero();
    }

    @Test
    void nextWithoutRepeatStopsAtEnd() {
        loadTwo();
        player.play();
        assertThat(player.next().index()).isEqualTo(1);
        PlayerState end = player.next();
        assertThat(end.index()).isZero();
        assertThat(end.status()).isEqualTo(PlayerStatus.STOPPED);
    }

    @Test
    void nextWithRepeatAllWraps() {
        loadTwo();
        player.setRepeatMode(RepeatMode.ALL);
        player.play();
        player.next();
        PlayerState state = player.next();
        assertThat(state.index()).isZero();
        assertThat(state.status()).isEqualTo(PlayerStatus.PLAYING);
    }

    @Test
    void repeatOneStaysOnSong() {
        loadTwo();
        player.setRepeatMode(RepeatMode.ONE);
        assertThat(player.next().index()).isZero();
        assertThat(player.previous().index()).isZero();
    }

    @Test
    void previous() {
        loadTwo();
        assertThat(player.previous().index()).isZero();
        player.next();
        assertThat(player.previous().index()).isZero();

        player.setRepeatMode(RepeatMode.ALL);
        assertThat(player.previous().index()).isEqualTo(1);
    }
}
