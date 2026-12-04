package fr.natixis.playlist_api.controller;


import fr.natixis.playlist_api.dto.playlist.AddSongRequest;
import fr.natixis.playlist_api.dto.playlist.MoveSongRequest;
import fr.natixis.playlist_api.dto.playlist.PlaylistRequest;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.dto.playlist.PlaylistSummary;
import fr.natixis.playlist_api.dto.playlist.RecommendationResponse;
import fr.natixis.playlist_api.dto.playlist.ReorderRequest;
import fr.natixis.playlist_api.dto.playlist.ShuffleResponse;
import fr.natixis.playlist_api.exception.InvalidRequestException;
import fr.natixis.playlist_api.service.ExportService;
import fr.natixis.playlist_api.service.PlaylistService;
import fr.natixis.playlist_api.service.RecommendationService;
import fr.natixis.playlist_api.shuffle.ShuffleType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@Tag(name = "Playlists", description = "Playlist CRUD, content, shuffle, recommendations and export")
public class PlaylistController {

    private static final int MAX_RECOMMENDATIONS = 50;

    private final PlaylistService playlists;
    private final RecommendationService recommendations;
    private final ExportService exports;

    public PlaylistController(PlaylistService playlists, RecommendationService recommendations, ExportService exports) {
        this.playlists = playlists;
        this.recommendations = recommendations;
        this.exports = exports;
    }

    // ---- CRUD (création, lecture, modification, suppression)

    @PostMapping
    @Operation(summary = "Create a playlist")
    public ResponseEntity<PlaylistResponse> create(@Valid @RequestBody PlaylistRequest request) {
        PlaylistResponse created = playlists.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List playlists (paginated summaries)")
    public Page<PlaylistSummary> list(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return playlists.list(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a playlist with its songs in order")
    public PlaylistResponse get(@PathVariable Long id) {
        return playlists.get(id);
    }

    @PutMapping("/{id}")
    public PlaylistResponse update(@PathVariable Long id, @Valid @RequestBody PlaylistRequest request) {
        return playlists.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        playlists.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---- contenu et ordre

    @PostMapping("/{id}/songs")
    @Operation(summary = "Add a song (at the end, or at a given position)")
    public ResponseEntity<PlaylistResponse> addSong(@PathVariable Long id, @Valid @RequestBody AddSongRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(playlists.addSong(id, request));
    }

    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<Void> removeSong(@PathVariable Long id, @PathVariable Long songId) {
        playlists.removeSong(id, songId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/songs/{songId}/position")
    @Operation(summary = "Move one song to a new position")
    public PlaylistResponse moveSong(@PathVariable Long id, @PathVariable Long songId,
                                     @Valid @RequestBody MoveSongRequest request) {
        return playlists.moveSong(id, songId, request.position());
    }

    @PutMapping("/{id}/order")
    @Operation(summary = "Set the complete order of the playlist")
    public PlaylistResponse reorder(@PathVariable Long id, @Valid @RequestBody ReorderRequest request) {
        return playlists.reorder(id, request.songIds());
    }

    // ---- mélange, recommandations, export

    @PostMapping("/{id}/shuffle")
    @Operation(summary = "Shuffle with the chosen strategy; the playlist is only changed when apply=true")
    public ShuffleResponse shuffle(@PathVariable Long id,
                                   @RequestParam(defaultValue = "RANDOM") ShuffleType strategy,
                                   @RequestParam(defaultValue = "false") boolean apply) {
        return playlists.shuffle(id, strategy, apply);
    }

    @GetMapping("/{id}/recommendations")
    @Operation(summary = "Recommend songs that are not in the playlist yet")
    public List<RecommendationResponse> recommendations(@PathVariable Long id,
                                                        @RequestParam(defaultValue = "10") int limit) {
        if (limit < 1 || limit > MAX_RECOMMENDATIONS) {
            throw new InvalidRequestException("limit must be between 1 and " + MAX_RECOMMENDATIONS);
        }
        return recommendations.forPlaylist(id, limit);
    }

    @GetMapping("/{id}/export")
    @Operation(summary = "Export the playlist (formats: see /api/export-formats)")
    public ResponseEntity<String> export(@PathVariable Long id, @RequestParam(defaultValue = "json") String format) {
        ExportService.ExportResult result = exports.export(id, format);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(result.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(result.filename()).build().toString())
                .body(result.content());
    }
}
