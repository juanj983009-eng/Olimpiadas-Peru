package com.olimpiadas.exception;

/**
 * Contenedor inmutable que encapsula el cuerpo de la respuesta y el codigo de estado HTTP.
 *
 * @param <T> el tipo del cuerpo de la respuesta.
 */
public final class ResponseEntity<T> {

    private final T body;
    private final int statusCode;

    private ResponseEntity(T body, int statusCode) {
        this.body = body;
        this.statusCode = statusCode;
    }

    /**
     * Define el codigo de estado HTTP para la respuesta.
     *
     * @param <T> el tipo del cuerpo.
     * @param statusCode codigo de estado HTTP.
     * @return un ResponseEntityBuilder para configurar el cuerpo.
     */
    public static <T> ResponseEntityBuilder<T> status(int statusCode) {
        return new ResponseEntityBuilder<>(statusCode);
    }

    public T getBody() {
        return body;
    }

    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Constructor para construir instancias de ResponseEntity.
     *
     * @param <T> el tipo del cuerpo.
     */
    public static class ResponseEntityBuilder<T> {
        private final int statusCode;

        public ResponseEntityBuilder(int statusCode) {
            this.statusCode = statusCode;
        }

        /**
         * Asocia el cuerpo de la respuesta y construye la instancia de ResponseEntity.
         *
         * @param body cuerpo de la respuesta.
         * @return una instancia de ResponseEntity.
         */
        public ResponseEntity<T> body(T body) {
            return new ResponseEntity<>(body, this.statusCode);
        }
    }
}
