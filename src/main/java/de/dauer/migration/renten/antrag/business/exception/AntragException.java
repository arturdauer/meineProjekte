package de.dauer.migration.renten.antrag.business.exception;

import java.io.Serial;

public class AntragException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -842946189992344520L;

    public AntragException(final Exception cause) {
        super(cause);
    }
}
