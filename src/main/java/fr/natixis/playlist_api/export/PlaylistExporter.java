package fr.natixis.playlist_api.export;


import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;

/**
 * Pattern stratégie pour les formats d'export.
 *
 */
public interface PlaylistExporter {

    /** Identifiant en minuscules utilisé dans l'API, par ex. "json", "m3u", "csv". */
    String format();

    String contentType();

    String fileExtension();

    String export(PlaylistResponse playlist);
}
