package fr.natixis.playlist_api.export;

import fr.natixis.playlist_api.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Component
public class ExporterRegistry {

    private final Map<String, PlaylistExporter> exporters = new TreeMap<>();

    public ExporterRegistry(List<PlaylistExporter> available) {
        available.forEach(exporter -> exporters.put(exporter.format(), exporter));
    }

    public PlaylistExporter get(String format) {
        PlaylistExporter exporter = exporters.get(format == null ? "" : format.toLowerCase(Locale.ROOT));
        if (exporter == null) {
            throw new InvalidRequestException("Unsupported export format '%s'. Supported: %s"
                    .formatted(format, formats()));
        }
        return exporter;
    }

    public List<String> formats() {
        return List.copyOf(exporters.keySet());
    }
}
