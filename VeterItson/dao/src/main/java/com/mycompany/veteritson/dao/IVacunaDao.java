package com.mycompany.veteritson.dao;

import com.mycompany.veteritson.entidades.Vacuna;
import java.util.List;

/** Acceso al catálogo de vacunas del almacén. */
public interface IVacunaDao {
    Vacuna guardar(Vacuna vacuna);
    Vacuna actualizar(Vacuna vacuna);
    void eliminar(int id);
    Vacuna buscarPorId(int id);
    List<Vacuna> listar();
    /** Busca por nombre comercial, fabricante o registro sanitario (contiene el texto, sin importar mayúsculas). */
    List<Vacuna> buscar(String texto);
}
