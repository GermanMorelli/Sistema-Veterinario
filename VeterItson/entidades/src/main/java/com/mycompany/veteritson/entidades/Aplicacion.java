package com.mycompany.veteritson.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Renglón de la cartilla: una vacuna del catálogo aplicada (o por aplicar) a una mascota.
 */
@Entity
@Table(name = "aplicacion")
public class Aplicacion {

    public static final String APLICADA = "Aplicada";
    public static final String PENDIENTE = "Pendiente";
    public static final String CANCELADA = "Cancelada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAplicacion")
    private int idAplicacion;

    @Column(name = "idCartilla")
    private int idCartilla;

    @Column(name = "idVacuna")
    private int idVacuna;

    @Column(name = "fechaAplicacion")
    private LocalDate fechaAplicacion;

    @Column(name = "lote")
    private String lote;

    @Column(name = "estado")
    private String estado;

    public Aplicacion() {
    }

    public Aplicacion(int idCartilla, int idVacuna, LocalDate fechaAplicacion, String lote, String estado) {
        this.idCartilla = idCartilla;
        this.idVacuna = idVacuna;
        this.fechaAplicacion = fechaAplicacion;
        this.lote = lote;
        this.estado = estado;
    }

    public int getIdAplicacion() {
        return idAplicacion;
    }

    public void setIdAplicacion(int idAplicacion) {
        this.idAplicacion = idAplicacion;
    }

    public int getIdCartilla() {
        return idCartilla;
    }

    public void setIdCartilla(int idCartilla) {
        this.idCartilla = idCartilla;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public void setIdVacuna(int idVacuna) {
        this.idVacuna = idVacuna;
    }

    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    public void setFechaAplicacion(LocalDate fechaAplicacion) {
        this.fechaAplicacion = fechaAplicacion;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
