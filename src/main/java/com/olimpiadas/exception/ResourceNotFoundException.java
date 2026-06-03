package com.olimpiadas.exception;

/**
 * Excepcion que representa la ausencia de un recurso solicitado en el sistema.
 */
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Construye una nueva excepcion con el mensaje descriptivo especificado.
     *
     * @param mensaje el mensaje detallado del error.
     */
    public ResourceNotFoundException(String mensaje) {
        super(mensaje);
    }
}
