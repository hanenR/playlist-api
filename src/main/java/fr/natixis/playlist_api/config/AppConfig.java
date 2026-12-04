package fr.natixis.playlist_api.config;


import fr.natixis.playlist_api.recommendation.GenreCompatibility;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;

@Configuration
@EnableConfigurationProperties(PlaylistProperties.class)
public class AppConfig {

    /**
     * Source d'aléatoire partagée par les stratégies de mélange (java.util.Random est thread-safe).
     *
     */
    @Bean
    public Random shuffleRandom() {
        return new Random();
    }

    @Bean
    public GenreCompatibility genreCompatibility(PlaylistProperties properties) {
        return new GenreCompatibility(properties.compatibleGenres());
    }

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Music Playlist Management API")
                .description("Playlists, smart shuffling, recommendations, export and a global player")
                .version("1.0.0"));
    }
}
