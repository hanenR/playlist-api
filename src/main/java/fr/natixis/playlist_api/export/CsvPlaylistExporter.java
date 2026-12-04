package fr.natixis.playlist_api.export;


import fr.natixis.playlist_api.dto.playlist.EntryResponse;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import org.springframework.stereotype.Component;

/** CSV RFC 4180. Les cellules qui commencent par un caractère de formule sont neutralisées (injection CSV). */
@Component
public class CsvPlaylistExporter implements PlaylistExporter {

    private static final String EOL = "\r\n";

    @Override
    public String format() {
        return "csv";
    }

    @Override
    public String contentType() {
        return "text/csv";
    }

    @Override
    public String fileExtension() {
        return "csv";
    }

    @Override
    public String export(PlaylistResponse playlist) {
        StringBuilder out = new StringBuilder("position,id,title,artist,genre,durationSeconds,releaseYear").append(EOL);
        for (EntryResponse entry : playlist.songs()) {
            var song = entry.song();
            out.append(entry.position()).append(',')
                    .append(song.id()).append(',')
                    .append(cell(song.title())).append(',')
                    .append(cell(song.artist())).append(',')
                    .append(cell(song.genre())).append(',')
                    .append(song.durationSeconds()).append(',')
                    .append(song.releaseYear() == null ? "" : song.releaseYear())
                    .append(EOL);
        }
        return out.toString();
    }

    static String cell(String value) {
        String safe = value;
        if (!safe.isEmpty() && "=+-@\t\r".indexOf(safe.charAt(0)) >= 0) {
            safe = "'" + safe;
        }
        if (safe.contains(",") || safe.contains("\"") || safe.contains("\n") || safe.contains("\r")) {
            return '"' + safe.replace("\"", "\"\"") + '"';
        }
        return safe;
    }
}
