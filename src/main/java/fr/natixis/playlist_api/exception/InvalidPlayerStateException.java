package fr.natixis.playlist_api.exception;

/** L'action demandée sur le lecteur n'est pas possible dans son état actuel (HTTP 409). */
public class InvalidPlayerStateException extends ConflictException {

    public InvalidPlayerStateException(String message) {
        super(message);
    }
}
