package fr.natixis.playlist_api.recommendation;


import fr.natixis.playlist_api.domain.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Recommandation basée sur le contenu : score(candidat) = moyenne pondérée de toutes les
 * {@link ScoringRule}, chaque règle renvoyant une valeur dans [0,1]. Les chansons déjà présentes
 * dans la playlist et celles dont le score est 0 ne sont jamais renvoyées. Les égalités sont
 * départagées par l'id de la chanson, donc le résultat est déterministe.
 * Complexité : O(m * r) pour m candidats et r règles (+ O(m log m) pour le tri).
 */
@Component
public class Recommender {

    private final List<ScoringRule> rules;
    private final double totalWeight;

    public Recommender(List<ScoringRule> rules) {
        this.rules = List.copyOf(rules);
        this.totalWeight = rules.stream().mapToDouble(ScoringRule::weight).sum();
    }

    public List<Recommendation> recommend(List<Song> playlistSongs, Collection<Song> candidates, int limit) {
        if (playlistSongs.isEmpty() || limit <= 0) {
            return List.of();   // aucun contenu sur lequel baser une recommandation
        }
        PlaylistProfile profile = PlaylistProfile.of(playlistSongs);
        Set<Long> alreadyIn = new HashSet<>();
        playlistSongs.forEach(s -> alreadyIn.add(s.getId()));

        return candidates.stream()
                .filter(candidate -> !alreadyIn.contains(candidate.getId()))
                .map(candidate -> score(candidate, profile))
                .filter(recommendation -> recommendation.score() > 0.0)
                .sorted(Comparator.comparingDouble(Recommendation::score).reversed()
                        .thenComparing(r -> r.song().getId()))
                .limit(limit)
                .toList();
    }

    private Recommendation score(Song candidate, PlaylistProfile profile) {
        double weighted = 0.0;
        List<String> reasons = new ArrayList<>();
        for (ScoringRule rule : rules) {
            RuleResult result = rule.evaluate(candidate, profile);
            weighted += rule.weight() * result.score();
            if (result.reason() != null) {
                reasons.add(result.reason());
            }
        }
        return new Recommendation(candidate, weighted / totalWeight, List.copyOf(reasons));
    }
}
