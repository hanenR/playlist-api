package fr.natixis.playlist_api.export;


import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class JsonPlaylistExporter implements PlaylistExporter {

    private final ObjectMapper objectMapper;

    public JsonPlaylistExporter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String format() {
        return "json";
    }

    @Override
    public String contentType() {
        return "application/json";
    }

    @Override
    public String fileExtension() {
        return "json";
    }

    @Override
    public String export(PlaylistResponse playlist) {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(playlist);
    }
}
