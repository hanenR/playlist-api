package fr.natixis.playlist_api.exception;

/** La requête n'a pas de sens métier (HTTP 400). */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
