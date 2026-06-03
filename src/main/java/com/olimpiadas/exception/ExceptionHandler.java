package com.olimpiadas.exception;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotacion para marcar metodos manejadores de excepciones especificas.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExceptionHandler {
    /**
     * Clases de excepciones que seran capturadas por el metodo anotado.
     *
     * @return arreglo de clases de excepciones.
     */
    Class<? extends Throwable>[] value();
}
