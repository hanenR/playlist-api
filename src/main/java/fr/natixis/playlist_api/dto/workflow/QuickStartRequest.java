package fr.natixis.playlist_api.dto.workflow;


import fr.natixis.playlist_api.shuffle.ShuffleType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Workflow en plusieurs étapes : créer une playlist à partir de song de départ, la compléter
 * avec des recommandations, éventuellement la mélanger, puis lancer sa lecture.
 */
public record QuickStartRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description,
        @NotEmpty List<@NotNull Long> seedSongIds,
        @Min(0) @Max(50) int recommendationCount,
        ShuffleType shuffleStrategy,
        boolean autoPlay) {
}
