package com.focusday.focusdayapi.exception;

public class YouVersionUnavailableException extends RuntimeException {
    public YouVersionUnavailableException(Throwable cause) {
        super("No se pudo obtener el versículo diario desde YouVersion.", cause);
    }
}
