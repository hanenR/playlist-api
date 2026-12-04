package fr.natixis.playlist_api.export;


import fr.natixis.playlist_api.dto.playlist.EntryResponse;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import org.springframework.stereotype.Component;

/**
 * Exporte une playlist au format M3U étendu ({@code audio/x-mpegurl}).
 *
 */
@Component
public class M3uPlaylistExporter implements PlaylistExporter {

    @Override
    public String format() {
        return "m3u";
    }

    @Override
    public String contentType() {
        return "audio/x-mpegurl";
    }

    @Override
    public String fileExtension() {
        return "m3u";
    }

    @Override
    public String export(PlaylistResponse playlist) {
        StringBuilder out = new StringBuilder("#EXTM3U\n");
        out.append("#PLAYLIST:").append(singleLine(playlist.name())).append('\n');
        for (EntryResponse entry : playlist.songs()) {
            var song = entry.song();
            out.append("#EXTINF:").append(song.durationSeconds()).append(',')
                    .append(singleLine(song.artist())).append(" - ").append(singleLine(song.title())).append('\n')
                    .append("/api/songs/").append(song.id()).append('\n');
        }
        return out.toString();
    }

    /** Un format basé sur les lignes ne doit jamais contenir de retours à la ligne venant des données utilisateur. */
    private static String singleLine(String value) {
        return value.replaceAll("[\\r\\n]+", " ");
    }
}
