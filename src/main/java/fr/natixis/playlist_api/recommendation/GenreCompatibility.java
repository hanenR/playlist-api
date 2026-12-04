package fr.natixis.playlist_api.recommendation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Relation symétrique « le genre A va bien avec le genre B », construite à partir de la configuration. */
public class GenreCompatibility {

    private final Map<String, Set<String>> compatible = new HashMap<>();

    public GenreCompatibility(Map<String, List<String>> config) {
        if (config == null) {
            return;
        }
        config.forEach((genre, others) -> {
            for (String other : others) {
                link(genre, other);
                link(other, genre);
            }
        });
    }

    private void link(String a, String b) {
        compatible.computeIfAbsent(a.toLowerCase(Locale.ROOT), k -> new HashSet<>()).add(b.toLowerCase(Locale.ROOT));
    }

    public boolean areCompatible(String genreA, String genreB) {
        return compatible.getOrDefault(genreA.toLowerCase(Locale.ROOT), Set.of())
                .contains(genreB.toLowerCase(Locale.ROOT));
    }
}
