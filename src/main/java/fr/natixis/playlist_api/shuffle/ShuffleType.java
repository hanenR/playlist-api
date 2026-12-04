package fr.natixis.playlist_api.shuffle;

public enum ShuffleType {
    /** Permutation aléatoire uniforme. */
    RANDOM,
    /** Aléatoire, mais évite si possible de jouer deux fois de suite le même artiste. */
    SMART,
    /** Répartit chaque genre de façon régulière sur toute la liste. */
    GENRE_BALANCED
}
