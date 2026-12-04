package fr.natixis.playlist_api.controller;


import fr.natixis.playlist_api.dto.song.SongRequest;
import fr.natixis.playlist_api.dto.song.SongResponse;
import fr.natixis.playlist_api.service.SongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

@RestController
@RequestMapping("/api/songs")
@Tag(name = "Songs", description = "Song catalogue")
public class SongController {

    private final SongService service;

    public SongController(SongService service) {
        this.service = service;
    }

    // ---- CRUD (création, lecture, modification, suppression)

    @PostMapping
    @Operation(summary = "Add a song to the catalogue")
    public ResponseEntity<SongResponse> create(@Valid @RequestBody SongRequest request) {
        SongResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List songs (paginated), optionally filtered by genre and/or artist")
    public Page<SongResponse> search(@RequestParam(required = false) String genre,
                                     @RequestParam(required = false) String artist,
                                     @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.search(genre, artist, pageable);
    }

    @GetMapping("/{id}")
    public SongResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public SongResponse update(@PathVariable Long id, @Valid @RequestBody SongRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
