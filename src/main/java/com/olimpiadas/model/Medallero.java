package com.olimpiadas.model;

/**
 * Entidad Medallero que mapea 1:1 con la tabla 'medallero' en PostgreSQL.
 */
public class Medallero {

    private String pais;
    private int oro;
    private int plata;
    private int bronce;

    public Medallero() {
    }

    public Medallero(String pais, int oro, int plata, int bronce) {
        this.pais = pais;
        this.oro = oro;
        this.plata = plata;
        this.bronce = bronce;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public int getOro() {
        return oro;
    }

    public void setOro(int oro) {
        if (oro < 0) throw new IllegalArgumentException("Las medallas de oro no pueden ser negativas.");
        this.oro = oro;
    }

    public int getPlata() {
        return plata;
    }

    public void setPlata(int plata) {
        if (plata < 0) throw new IllegalArgumentException("Las medallas de plata no pueden ser negativas.");
        this.plata = plata;
    }

    public int getBronce() {
        return bronce;
    }

    public void setBronce(int bronce) {
        if (bronce < 0) throw new IllegalArgumentException("Las medallas de bronce no pueden ser negativas.");
        this.bronce = bronce;
    }

    @Override
    public String toString() {
        return "Medallero{" +
                "pais='" + pais + '\'' +
                ", oro=" + oro +
                ", plata=" + plata +
                ", bronce=" + bronce +
                '}';
    }
}
