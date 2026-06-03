package com.olimpiadas.exception;

/**
 * POJO para representar la estructura detallada de las respuestas de error HTTP.
 */
public class ErrorDetails {

    private String timestamp;
    private String mensaje;
    private String detalles;
    private int codigoEstado;

    public ErrorDetails() {
    }

    public ErrorDetails(String timestamp, String mensaje, String detalles, int codigoEstado) {
        this.timestamp = timestamp;
        this.mensaje = mensaje;
        this.detalles = detalles;
        this.codigoEstado = codigoEstado;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getDetalles() {
        return detalles;
    }

    public void setDetalles(String detalles) {
        this.detalles = detalles;
    }

    public int getCodigoEstado() {
        return codigoEstado;
    }

    public void setCodigoEstado(int codigoEstado) {
        this.codigoEstado = codigoEstado;
    }
}
