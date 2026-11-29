package com.mycompany.veteritson.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Vacuna del catálogo del almacén: lo que la clínica tiene disponible para aplicar.
 * Cada vez que se aplica una (ver {@link Aplicacion}) se descuenta una existencia.
 */
@Entity
@Table(name = "vacuna")
public class Vacuna {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idVacuna")
    private int idVacuna;

    @Column(name = "nombreComercial")
    private String nombreComercial;

    @Column(name = "fabricante")
    private String fabricante;

    @Column(name = "registroSanitario")
    private String registroSanitario;

    @Column(name = "presentacion")
    private String presentacion;

    @Column(name = "existencias")
    private int existencias;

    @Column(name = "precio")
    private double precio;

    public Vacuna() {
    }

    public Vacuna(String nombreComercial, String fabricante, String registroSanitario,
            String presentacion, int existencias, double precio) {
        this.nombreComercial = nombreComercial;
        this.fabricante = fabricante;
        this.registroSanitario = registroSanitario;
        this.presentacion = presentacion;
        this.existencias = existencias;
        this.precio = precio;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public void setIdVacuna(int idVacuna) {
        this.idVacuna = idVacuna;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    public String getRegistroSanitario() {
        return registroSanitario;
    }

    public void setRegistroSanitario(String registroSanitario) {
        this.registroSanitario = registroSanitario;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public int getExistencias() {
        return existencias;
    }

    public void setExistencias(int existencias) {
        this.existencias = existencias;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }
}
