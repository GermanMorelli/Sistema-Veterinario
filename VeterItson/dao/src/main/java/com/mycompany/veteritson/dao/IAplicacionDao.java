package com.mycompany.veteritson.dao;

import com.mycompany.veteritson.entidades.Aplicacion;
import java.util.List;

/** Acceso a las vacunas aplicadas (renglones de la cartilla). */
public interface IAplicacionDao {
    Aplicacion guardar(Aplicacion aplicacion);

    /**
     * Guarda la aplicación y descuenta una existencia de la vacuna del catálogo,
     * todo en la misma transacción. Falla si ya no hay existencias.
     */
    Aplicacion guardarDescontandoExistencia(Aplicacion aplicacion);

    Aplicacion actualizar(Aplicacion aplicacion);
    void eliminar(int id);
    Aplicacion buscarPorId(int id);
    List<Aplicacion> listar();
    List<Aplicacion> listarPorCartilla(int idCartilla);
}
