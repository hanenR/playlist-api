package fr.natixis.playlist_api.recommendation;


import fr.natixis.playlist_api.domain.Song;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Plus le genre du candidat est présent dans la playlist, meilleur est le score. */
@Component
public class GenreMatchRule implements ScoringRule {

    @Override
    public double weight() {
        return 0.5;
    }

    @Override
    public RuleResult evaluate(Song candidate, PlaylistProfile profile) {
        double share = profile.genreShare().getOrDefault(candidate.getGenre().toLowerCase(Locale.ROOT), 0.0);
        if (share == 0.0) {
            return RuleResult.NONE;
        }
        return new RuleResult(share, "Genre '%s' makes up %d%% of the playlist"
                .formatted(candidate.getGenre(), Math.round(share * 100)));
    }
}
