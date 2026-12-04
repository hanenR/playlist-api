package fr.natixis.playlist_api.service;


import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.export.ExporterRegistry;
import fr.natixis.playlist_api.export.PlaylistExporter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExportService {

    private final PlaylistService playlistService;
    private final ExporterRegistry exporters;

    public ExportService(PlaylistService playlistService, ExporterRegistry exporters) {
        this.playlistService = playlistService;
        this.exporters = exporters;
    }

    public record ExportResult(String content, String contentType, String filename) {
    }

    @Transactional(readOnly = true)
    public ExportResult export(Long playlistId, String format) {
        PlaylistExporter exporter = exporters.get(format);       // 400 avant de toucher à la base de données
        PlaylistResponse playlist = playlistService.get(playlistId);
        String safeName = playlist.name().replaceAll("[^A-Za-z0-9._-]+", "_");
        return new ExportResult(exporter.export(playlist), exporter.contentType(),
                safeName + "." + exporter.fileExtension());
    }

    public List<String> formats() {
        return exporters.formats();
    }
}
