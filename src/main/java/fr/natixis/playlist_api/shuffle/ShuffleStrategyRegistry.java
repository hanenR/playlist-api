package fr.natixis.playlist_api.shuffle;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Choisit la stratégie voulue à l'exécution. Spring injecte TOUS les beans {@link ShuffleStrategy},
 * donc le registre n'a jamais besoin d'être modifié quand on ajoute une stratégie (principe
 * ouvert/fermé).
 */
@Component
public class ShuffleStrategyRegistry {

    private final Map<ShuffleType, ShuffleStrategy> strategies = new EnumMap<>(ShuffleType.class);

    public ShuffleStrategyRegistry(List<ShuffleStrategy> available) {
        for (ShuffleStrategy strategy : available) {
            strategies.put(strategy.type(), strategy);
        }
    }

    public ShuffleStrategy get(ShuffleType type) {
        ShuffleStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("No shuffle strategy registered for " + type);
        }
        return strategy;
    }
}
