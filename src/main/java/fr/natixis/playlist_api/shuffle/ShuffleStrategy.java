package fr.natixis.playlist_api.shuffle;



import fr.natixis.playlist_api.domain.Song;

import java.util.List;

/**
 * Pattern stratégie : une implémentation par {@link ShuffleType}. Les implémentations sont des
 * beans Spring, donc ajouter un algorithme demande seulement une nouvelle classe {@code @Component}
 * et une nouvelle valeur d'enum.
 */
public interface ShuffleStrategy {

    ShuffleType type();

    /** @return une NOUVELLE liste avec les mêmes chansons dans un ordre différent ; l'entrée n'est jamais modifiée */
    List<Song> shuffle(List<Song> songs);
}
