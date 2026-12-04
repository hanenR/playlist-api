package fr.natixis.playlist_api.controller;


import fr.natixis.playlist_api.dto.player.LoadPlayerRequest;
import fr.natixis.playlist_api.dto.player.RepeatModeRequest;
import fr.natixis.playlist_api.player.MusicPlayer;
import fr.natixis.playlist_api.player.PlayerState;
import fr.natixis.playlist_api.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Contrôle l'UNIQUE Player global partagé par tous les clients de l'application. */
@RestController
@RequestMapping("/api/player")
@Tag(name = "Player", description = "Global music player (single instance, thread-safe)")
public class PlayerController {

    private final MusicPlayer player;
    private final PlayerService playerService;

    public PlayerController(MusicPlayer player, PlayerService playerService) {
        this.player = player;
        this.playerService = playerService;
    }

    @GetMapping
    @Operation(summary = "Current state of the player")
    public PlayerState state() {
        return player.getState();
    }

    @PostMapping("/load")
    @Operation(summary = "Load a playlist in the queue (optionally shuffled); playback is stopped")
    public PlayerState load(@Valid @RequestBody LoadPlayerRequest request) {
        return playerService.load(request.playlistId(), request.shuffleStrategy());
    }

    @PostMapping("/play")
    public PlayerState play() {
        return player.play();
    }

    @PostMapping("/pause")
    public PlayerState pause() {
        return player.pause();
    }

    @PostMapping("/stop")
    public PlayerState stop() {
        return player.stop();
    }

    @PostMapping("/next")
    public PlayerState next() {
        return player.next();
    }

    @PostMapping("/previous")
    public PlayerState previous() {
        return player.previous();
    }

    @PutMapping("/mode")
    @Operation(summary = "Set the repeat mode: NONE, ALL or ONE")
    public PlayerState mode(@Valid @RequestBody RepeatModeRequest request) {
        return player.setRepeatMode(request.repeat());
    }
}
