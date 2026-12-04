package fr.natixis.playlist_api.controller;


import fr.natixis.playlist_api.service.ExportService;
import fr.natixis.playlist_api.shuffle.ShuffleType;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/** Endpoints info : ce que le client peut passer comme {@code strategy} / {@code format}. */
@RestController
@RequestMapping("/api")
@Tag(name = "Catalog", description = "Available shuffle strategies and export formats")
public class CatalogController {

    private final ExportService exports;

    public CatalogController(ExportService exports) {
        this.exports = exports;
    }

    @GetMapping("/shuffle-strategies")
    public List<ShuffleType> shuffleStrategies() {
        return Arrays.asList(ShuffleType.values());
    }

    @GetMapping("/export-formats")
    public List<String> exportFormats() {
        return exports.formats();
    }
}
