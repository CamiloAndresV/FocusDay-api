package com.focusday.focusdayapi.exception;

public class YouVersionNotConfiguredException extends RuntimeException {
    public YouVersionNotConfiguredException() {
        super("Configura YVP_APP_KEY en el archivo .env para habilitar el versículo diario.");
    }
}
