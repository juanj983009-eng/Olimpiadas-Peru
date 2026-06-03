package com.olimpiadas.exception;

/**
 * Excepción personalizada de negocio para reportar fallos de validación.
 */
public class ValidacionNegocioException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public ValidacionNegocioException(String mensaje) {
        super(mensaje);
    }
}
