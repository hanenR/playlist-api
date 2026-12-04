package fr.natixis.playlist_api.recommendation;


import fr.natixis.playlist_api.domain.Song;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Les chansons d'un artiste déjà présent dans la playlist sont de bons candidats. */
@Component
public class ArtistAffinityRule implements ScoringRule {

    @Override
    public double weight() {
        return 0.2;
    }

    @Override
    public RuleResult evaluate(Song candidate, PlaylistProfile profile) {
        if (profile.artists().contains(candidate.getArtist().toLowerCase(Locale.ROOT))) {
            return new RuleResult(1.0, "Artist '%s' is already in the playlist".formatted(candidate.getArtist()));
        }
        return RuleResult.NONE;
    }
}
