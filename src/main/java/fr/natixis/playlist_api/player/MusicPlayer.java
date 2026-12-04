package fr.natixis.playlist_api.player;




import fr.natixis.playlist_api.exception.InvalidPlayerStateException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;


/**
 * Lecteur de musique unique de l'application (singleton).
 *
 * <p><b>Thread-safe :</b> plusieurs requêtes HTTP (donc plusieurs threads) peuvent l'utiliser en
 * même temps. Toutes les méthodes publiques prennent le même verrou ({@link ReentrantLock}) :
 * un seul thread à la fois modifie l'état, ce qui évite les états incohérents
 * (ex. statut PLAYING avec une file vide).
 *
 * <p>{@link #getState()} renvoie une copie figée, que l'appelant peut lire sans risque.
 *
 * <p>L'état est gardé en mémoire uniquement : il est perdu au redémarrage.
 */
@Component
public class MusicPlayer {

    private final ReentrantLock lock = new ReentrantLock();

    // ---- protégé par "lock" ----
    private PlayerStatus status = PlayerStatus.STOPPED;
    private Long playlistId;
    private List<SongInfo> queue = List.of();
    private int index;
    private RepeatMode repeatMode = RepeatMode.NONE;

    /** Remplace la file (on en garde une copie privée) et arrête la lecture. */
    public PlayerState load(Long playlistId, List<SongInfo> songs) {
        lock.lock();
        try {
            this.playlistId = playlistId;
            this.queue = List.copyOf(songs);
            this.index = 0;
            this.status = PlayerStatus.STOPPED;
            return snapshot();
        } finally {
            lock.unlock();
        }
    }


    /** Lance ou reprend la lecture. L'appeler quand la lecture est déjà en cours ne fait rien. */
    public PlayerState play() {
        lock.lock();
        try {
            requireNonEmptyQueue("play");
            status = PlayerStatus.PLAYING;
            return snapshot();
        } finally {
            lock.unlock();
        }
    }

    public PlayerState pause() {
        lock.lock();
        try {
            if (status != PlayerStatus.PLAYING) {
                throw new InvalidPlayerStateException("Cannot pause: the player is " + status);
            }
            status = PlayerStatus.PAUSED;
            return snapshot();
        } finally {
            lock.unlock();
        }
    }

    public PlayerState stop() {
        lock.lock();
        try {
            status = PlayerStatus.STOPPED;
            index = 0;
            return snapshot();
        } finally {
            lock.unlock();
        }
    }

    public PlayerState next() {
        lock.lock();
        try {
            requireNonEmptyQueue("go to the next song");
            if (repeatMode == RepeatMode.ONE) {
                return snapshot();
            }
            if (index + 1 < queue.size()) {
                index++;
            } else if (repeatMode == RepeatMode.ALL) {
                index = 0;
            } else {                        // fin de file, sans répétition
                index = 0;
                status = PlayerStatus.STOPPED;
            }
            return snapshot();
        } finally {
            lock.unlock();
        }
    }

    public PlayerState previous() {
        lock.lock();
        try {
            requireNonEmptyQueue("go to the previous song");
            if (repeatMode == RepeatMode.ONE) {
                return snapshot();
            }
            if (index > 0) {
                index--;
            } else if (repeatMode == RepeatMode.ALL) {
                index = queue.size() - 1;
            }
            return snapshot();
        } finally {
            lock.unlock();
        }
    }

    public PlayerState setRepeatMode(RepeatMode mode) {
        lock.lock();
        try {
            this.repeatMode = mode;
            return snapshot();
        } finally {
            lock.unlock();
        }
    }

    public PlayerState getState() {
        lock.lock();
        try {
            return snapshot();
        } finally {
            lock.unlock();
        }
    }

    // ---- méthodes privées : toujours appelées avec le verrou détenu ----

    private void requireNonEmptyQueue(String action) {
        if (queue.isEmpty()) {
            throw new InvalidPlayerStateException("Cannot " + action + ": the queue is empty, load a playlist first");
        }
    }

    private PlayerState snapshot() {
        SongInfo current = queue.isEmpty() ? null : queue.get(index);
        return new PlayerState(status, playlistId, current, index, queue.size(), queue, repeatMode);
    }
}
