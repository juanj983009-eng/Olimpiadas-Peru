package com.olimpiadas.model;

import java.time.LocalDateTime;

/**
 * Entidad de dominio que representa a un atleta inscrito en las Olimpiadas.
 */
public class Atleta {

    private int id;
    private String nombres;
    private String apellidos;
    private String disciplina;
    private String categoria;
    private String dniPasaporte;
    private String paisCodigo;
    private LocalDateTime fechaRegistro;
    private boolean activo = true;

    public Atleta() {
        this.fechaRegistro = LocalDateTime.now();
    }

    public Atleta(String nombres, String apellidos,
                  String disciplina, String categoria,
                  String dniPasaporte) {
        this.nombres       = nombres;
        this.apellidos     = apellidos;
        this.disciplina    = disciplina;
        this.categoria     = categoria;
        this.dniPasaporte  = dniPasaporte;
        this.fechaRegistro = LocalDateTime.now();
    }

    public Atleta(String nombres, String apellidos,
                  String disciplina, String categoria,
                  String dniPasaporte, String paisCodigo) {
        this.nombres       = nombres;
        this.apellidos     = apellidos;
        this.disciplina    = disciplina;
        this.categoria     = categoria;
        this.dniPasaporte  = dniPasaporte;
        this.paisCodigo    = paisCodigo;
        this.fechaRegistro = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        if (nombres == null || nombres.isBlank()) {
            throw new IllegalArgumentException("El campo 'nombres' no puede estar vacio.");
        }
        this.nombres = nombres.strip();
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("El campo 'apellidos' no puede estar vacio.");
        }
        this.apellidos = apellidos.strip();
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDniPasaporte() {
        return dniPasaporte;
    }

    public void setDniPasaporte(String dniPasaporte) {
        this.dniPasaporte = dniPasaporte;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getPaisCodigo() {
        return paisCodigo;
    }

    public void setPaisCodigo(String paisCodigo) {
        this.paisCodigo = paisCodigo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Atleta{" +
               "id=" + id +
               ", nombres='" + nombres + '\'' +
               ", apellidos='" + apellidos + '\'' +
               ", disciplina='" + disciplina + '\'' +
               ", categoria='" + categoria + '\'' +
               ", dniPasaporte='" + dniPasaporte + '\'' +
               ", paisCodigo='" + paisCodigo + '\'' +
               ", fechaRegistro=" + fechaRegistro +
               ", activo=" + activo +
               '}';
    }
}
