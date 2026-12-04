package fr.natixis.playlist_api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

/** Récupère la section {@code playlist.*} du fichier application.yml. */
@ConfigurationProperties(prefix = "playlist")
public record PlaylistProperties(Map<String, List<String>> compatibleGenres) {
}
