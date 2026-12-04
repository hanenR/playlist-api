package fr.natixis.playlist_api.dto.playlist;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Le nouvel ordre complet : doit contenir exactement les ids actuellement dans la playlist. */
public record ReorderRequest(@NotNull List<@NotNull Long> songIds) {
}
