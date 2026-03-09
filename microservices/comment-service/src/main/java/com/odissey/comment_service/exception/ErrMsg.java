package com.odissey.comment_service.exception;

public class ErrMsg {

    public final static String INSERT_COMMENT_FAILED = "Errore nell'inserimento del commento";
    public final static String BANNED_UNTIL = "Non puoi scrivere commenti fino al ";

    public final static String REASON_ALREADY_EXISTS = "Una motivazione con quel nome esiste già";
    public final static String ERROR_CREATE_REPORT = "Impossibile creare la segnalazione. Riprovare più tardi.";
    public final static String ERROR_DUPLICATE_REPORT = "Hai già segnalato questo commento";
    public final static String SAME_USER = "Non puoi segnalare un commento scritto da te stesso.";
    public final static String AUTHOR_NOT_FOUND = "Impossibile verificare l'authore del commento.";
    public final static String STATUS_NOT_ALLOWED = "Lo stato può essere solo O 'open' oppure C 'closed'.";
    public final static String OPEN_NOT_ALLOWED = "Non è possile settare lo stato 'O' -> 'open'";
    public final static String REPORTS_UPDATE_FAILED = "Il cambio stato delle segnalazioni non è andato a buon fine";

}
