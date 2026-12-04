package fr.natixis.playlist_api.recommendation;


import fr.natixis.playlist_api.domain.Song;

/**
 * Un critère du score de recommandation. Les règles sont des beans Spring : pour ajouter un
 * critère, il suffit d'ajouter un {@code @Component} qui implémente cette interface, le reste ne
 * change pas.
 */
public interface ScoringRule {

    /** Importance relative de la règle (le score final est une moyenne pondérée). */
    double weight();

    RuleResult evaluate(Song candidate, PlaylistProfile profile);
}
