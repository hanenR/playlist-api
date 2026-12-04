package fr.natixis.playlist_api.service;


import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.player.MusicPlayer;
import fr.natixis.playlist_api.player.PlayerState;
import fr.natixis.playlist_api.player.SongInfo;
import fr.natixis.playlist_api.shuffle.ShuffleStrategyRegistry;
import fr.natixis.playlist_api.shuffle.ShuffleType;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * Service qui charge une playlist de la base de données dans le {@link MusicPlayer}.
 *
 * <p>Il n'est volontairement pas transactionnel : la lecture en base se fait d'abord (dans sa
 * propre courte transaction), puis seulement ensuite on appelle le lecteur. Le verrou du lecteur
 * n'est donc jamais gardé pendant un accès à la base de données.
 */
@Service
public class PlayerService {

    private final PlaylistService playlistService;
    private final ShuffleStrategyRegistry shuffles;
    private final MusicPlayer player;

    public PlayerService(PlaylistService playlistService, ShuffleStrategyRegistry shuffles, MusicPlayer player) {
        this.playlistService = playlistService;
        this.shuffles = shuffles;
        this.player = player;
    }

    /** @param shuffleType optionnel : si null, l'ordre de la playlist est conservé */
    public PlayerState load(Long playlistId, ShuffleType shuffleType) {
        List<Song> songs = playlistService.songsInOrder(playlistId);
        if (shuffleType != null) {
            songs = shuffles.get(shuffleType).shuffle(songs);
        }
        return player.load(playlistId, songs.stream().map(SongInfo::from).toList());
    }
}
