package fr.natixis.playlist_api.exception;

/** La requête est valide mais entre en conflit avec l'état actuel (HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
