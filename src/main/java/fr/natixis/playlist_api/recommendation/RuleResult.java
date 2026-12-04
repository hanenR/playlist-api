package fr.natixis.playlist_api.recommendation;

/** Résultat d'une règle de score : score dans [0,1] et une raison lisible (null si le score est 0). */
public record RuleResult(double score, String reason) {

    public static final RuleResult NONE = new RuleResult(0.0, null);
}
