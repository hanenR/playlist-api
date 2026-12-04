package fr.natixis.playlist_api.player;

public enum RepeatMode {
    /** S'arrête à la fin de la file. */
    NONE,
    /** Repart de la première song à la fin de la file. */
    ALL,
    /** next() reste sur la song en cours (simule « répéter un titre »). */
    ONE
}
