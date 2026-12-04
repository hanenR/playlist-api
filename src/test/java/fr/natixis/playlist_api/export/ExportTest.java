package fr.natixis.playlist_api.export;

import fr.natixis.playlist_api.dto.playlist.EntryResponse;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.dto.song.SongResponse;
import fr.natixis.playlist_api.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExportTest {

    private final PlaylistResponse playlist = new PlaylistResponse(1L, "My\nList", null, Instant.now(), Instant.now(), 2, 400,
            List.of(new EntryResponse(0, new SongResponse(1L, "=evil, \"x\"", "Art\nist", "rock", 200, 2020)),
                    new EntryResponse(1, new SongResponse(2L, "Plain", "B", "pop", 200, null))));

    @Test
    void csv() {
        CsvPlaylistExporter exporter = new CsvPlaylistExporter();
        assertThat(exporter.format()).isEqualTo("csv");
        assertThat(exporter.contentType()).isEqualTo("text/csv");
        assertThat(exporter.fileExtension()).isEqualTo("csv");
        String out = exporter.export(playlist);
        assertThat(out).startsWith("position,id,title");
        assertThat(out).contains("\"'=evil, \"\"x\"\"\"");
        assertThat(out).contains("1,2,Plain,B,pop,200,\r\n");
    }

    @Test
    void m3u() {
        M3uPlaylistExporter exporter = new M3uPlaylistExporter();
        assertThat(exporter.format()).isEqualTo("m3u");
        assertThat(exporter.contentType()).isEqualTo("audio/x-mpegurl");
        assertThat(exporter.fileExtension()).isEqualTo("m3u");
        String out = exporter.export(playlist);
        assertThat(out).startsWith("#EXTM3U\n#PLAYLIST:My List\n");
        assertThat(out).contains("#EXTINF:200,B - Plain\n/api/songs/2\n");
    }

    @Test
    void json() {
        JsonPlaylistExporter exporter = new JsonPlaylistExporter(
                tools.jackson.databind.json.JsonMapper.builder().build());
        assertThat(exporter.format()).isEqualTo("json");
        assertThat(exporter.contentType()).isEqualTo("application/json");
        assertThat(exporter.fileExtension()).isEqualTo("json");
        assertThat(exporter.export(playlist)).contains("\"songCount\"").contains("Plain");
    }

    @Test
    void registry() {
        ExporterRegistry registry = new ExporterRegistry(List.of(new CsvPlaylistExporter(), new M3uPlaylistExporter()));
        assertThat(registry.formats()).containsExactly("csv", "m3u");
        assertThat(registry.get("CSV")).isInstanceOf(CsvPlaylistExporter.class);
        assertThatThrownBy(() -> registry.get("xml")).isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> registry.get(null)).isInstanceOf(InvalidRequestException.class);
    }
}
