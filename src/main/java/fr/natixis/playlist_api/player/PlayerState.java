package fr.natixis.playlist_api.player;

import java.util.List;

/**
 * Instantané immuable du lecteur. On le renvoie à la place des champs internes modifiables, pour
 * que les appelants puissent le lire librement depuis n'importe quel thread, sans jamais pouvoir
 * corrompre le lecteur.
 */
/**
 * Snapshot de l'état du lecteur à un moment donné.
 * Il peut donc être lu depuis n'importe quel thread sans risque, et l'appelant ne peut
 * pas modifier le lecteur par erreur.
 *
 * @param status      état de lecture : PLAYING, PAUSED ou STOPPED
 * @param playlistId  identifiant de la playlist chargée, ou {@code null} si aucune
 * @param currentSong chanson en cours, ou {@code null} si la file est vide
 * @param index       position de la chanson en cours dans la file (à partir de 0)
 * @param queueSize   nombre de chansons dans la file
 * @param queue       liste des chansons de la file (non modifiable)
 * @param repeatMode  mode de répétition : NONE, ONE ou ALL
 */
public record PlayerState(
        PlayerStatus status,
        Long playlistId,
        SongInfo currentSong,
        int index,
        int queueSize,
        List<SongInfo> queue,
        RepeatMode repeatMode) {
}
