package com.olimpiadas.model;

import java.time.LocalDateTime;

/**
 * Entidad de dominio que representa una competencia programada.
 * Incluye campos extendidos para albergar informacion del podio resuelta
 * mediante INNER/LEFT JOIN en la capa de datos.
 */
public class Competencia {

    private int id;
    private String disciplina;
    private String evento;
    private String fase;
    private LocalDateTime fechaHora;
    private String lugar;
    private String estado;
    private Integer atletaOroId;
    private Integer atletaPlataId;
    private Integer atletaBronceId;

    // Datos del podio resueltos en la persistencia para evitar antipatron N+1
    private String oroAtletaNombre;
    private String oroAtletaPais;
    private String plataAtletaNombre;
    private String plataAtletaPais;
    private String bronceAtletaNombre;
    private String bronceAtletaPais;

    public Competencia() {
    }

    public Competencia(String disciplina, String evento, String fase,
                      LocalDateTime fechaHora, String lugar, String estado) {
        this.disciplina = disciplina;
        this.evento     = evento;
        this.fase       = fase;
        this.fechaHora  = fechaHora;
        this.lugar      = lugar;
        this.estado     = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public String getFase() {
        return fase;
    }

    public void setFase(String fase) {
        this.fase = fase;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getAtletaOroId() {
        return atletaOroId;
    }

    public void setAtletaOroId(Integer atletaOroId) {
        this.atletaOroId = atletaOroId;
    }

    public Integer getAtletaPlataId() {
        return atletaPlataId;
    }

    public void setAtletaPlataId(Integer atletaPlataId) {
        this.atletaPlataId = atletaPlataId;
    }

    public Integer getAtletaBronceId() {
        return atletaBronceId;
    }

    public void setAtletaBronceId(Integer atletaBronceId) {
        this.atletaBronceId = atletaBronceId;
    }

    public String getOroAtletaNombre() {
        return oroAtletaNombre;
    }

    public void setOroAtletaNombre(String oroAtletaNombre) {
        this.oroAtletaNombre = oroAtletaNombre;
    }

    public String getOroAtletaPais() {
        return oroAtletaPais;
    }

    public void setOroAtletaPais(String oroAtletaPais) {
        this.oroAtletaPais = oroAtletaPais;
    }

    public String getPlataAtletaNombre() {
        return plataAtletaNombre;
    }

    public void setPlataAtletaNombre(String plataAtletaNombre) {
        this.plataAtletaNombre = plataAtletaNombre;
    }

    public String getPlataAtletaPais() {
        return plataAtletaPais;
    }

    public void setPlataAtletaPais(String plataAtletaPais) {
        this.plataAtletaPais = plataAtletaPais;
    }

    public String getBronceAtletaNombre() {
        return bronceAtletaNombre;
    }

    public void setBronceAtletaNombre(String bronceAtletaNombre) {
        this.bronceAtletaNombre = bronceAtletaNombre;
    }

    public String getBronceAtletaPais() {
        return bronceAtletaPais;
    }

    public void setBronceAtletaPais(String bronceAtletaPais) {
        this.bronceAtletaPais = bronceAtletaPais;
    }

    @Override
    public String toString() {
        return "Competencia{" +
               "id=" + id +
               ", disciplina='" + disciplina + '\'' +
               ", evento='" + evento + '\'' +
               ", fase='" + fase + '\'' +
               ", fechaHora=" + fechaHora +
               ", lugar='" + lugar + '\'' +
               ", estado='" + estado + '\'' +
               '}';
    }
}
