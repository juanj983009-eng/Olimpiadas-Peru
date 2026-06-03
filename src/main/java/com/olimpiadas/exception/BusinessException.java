package com.olimpiadas.exception;

/**
 * Excepcion base para errores relacionados con reglas de negocio del dominio.
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Construye una nueva excepcion de negocio con el mensaje detallado.
     *
     * @param mensaje el mensaje detallado del error.
     */
    public BusinessException(String mensaje) {
        super(mensaje);
    }
}
