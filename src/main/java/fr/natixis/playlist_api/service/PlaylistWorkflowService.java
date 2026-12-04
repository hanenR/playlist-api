package fr.natixis.playlist_api.service;


import fr.natixis.playlist_api.dto.playlist.PlaylistRequest;
import fr.natixis.playlist_api.dto.playlist.PlaylistResponse;
import fr.natixis.playlist_api.dto.workflow.QuickStartRequest;
import fr.natixis.playlist_api.dto.workflow.QuickStartResponse;
import fr.natixis.playlist_api.player.MusicPlayer;
import fr.natixis.playlist_api.player.PlayerState;
import org.springframework.stereotype.Service;

/**
 * Orchestre l'opération en plusieurs étapes « créer + recommander + (mélanger) + lire » (façade).
 *
 * <p>Cette classe n'est volontairement PAS {@code @Transactional}. L'étape 1 est une transaction
 * unique dans {@link PlaylistService}, validée quand la méthode se termine ; le lecteur n'est
 * touché qu'après, donc il ne peut jamais jouer une playlist annulée par un rollback. La méthode
 * transactionnelle est dans un autre bean exprès : un appel via {@code this} contournerait le
 * proxy Spring et l'annotation serait ignorée.
 *
 * <p>Limite connue : si l'étape 2 échouait après le commit, la playlist resterait (elle est
 * valide et peut être chargée à la main) ; il n'y a pas de logique de compensation.
 */
@Service
public class PlaylistWorkflowService {

    private final PlaylistService playlistService;
    private final PlayerService playerService;
    private final MusicPlayer player;

    public PlaylistWorkflowService(PlaylistService playlistService, PlayerService playerService, MusicPlayer player) {
        this.playlistService = playlistService;
        this.playerService = playerService;
        this.player = player;
    }

    public QuickStartResponse quickStart(QuickStartRequest request) {
        PlaylistResponse playlist = playlistService.createWithSongs(
                new PlaylistRequest(request.name(), request.description()),
                request.seedSongIds(),
                request.recommendationCount());

        PlayerState state = playerService.load(playlist.id(), request.shuffleStrategy());
        if (request.autoPlay()) {
            state = player.play();
        }
        return new QuickStartResponse(playlist, state);
    }
}
