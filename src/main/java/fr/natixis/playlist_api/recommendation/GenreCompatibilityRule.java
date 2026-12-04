package fr.natixis.playlist_api.recommendation;

import fr.natixis.playlist_api.domain.Song;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Valorise les genres compatibles avec ceux de la playlist (par ex. le metal pour une playlist
 * rock). Score = part totale de la playlist occupée par les genres compatibles avec le candidat.
 */
@Component
public class GenreCompatibilityRule implements ScoringRule {

    private final GenreCompatibility compatibility;

    public GenreCompatibilityRule(GenreCompatibility compatibility) {
        this.compatibility = compatibility;
    }

    @Override
    public double weight() {
        return 0.3;
    }

    @Override
    public RuleResult evaluate(Song candidate, PlaylistProfile profile) {
        String genre = candidate.getGenre().toLowerCase(Locale.ROOT);
        double score = 0.0;
        StringBuilder reason = new StringBuilder();
        // TreeMap : ordre déterministe du texte de la raison
        for (Map.Entry<String, Double> entry : new TreeMap<>(profile.genreShare()).entrySet()) {
            if (!entry.getKey().equals(genre) && compatibility.areCompatible(genre, entry.getKey())) {
                score += entry.getValue();
                if (!reason.isEmpty()) {
                    reason.append(", ");
                }
                reason.append("'%s' (%d%%)".formatted(entry.getKey(), Math.round(entry.getValue() * 100)));
            }
        }
        if (score == 0.0) {
            return RuleResult.NONE;
        }
        return new RuleResult(Math.min(score, 1.0),
                "Genre '%s' is compatible with %s".formatted(candidate.getGenre(), reason));
    }
}
