package fr.natixis.playlist_api.error;

import java.time.Instant;
import java.util.List;

/** Format d'erreur unique renvoyé par toute l'API. */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details) {
}
