package com.mycompany.veteritson.negocio;

import dto.VacunaDTO;
import java.util.List;

/** Reglas del catálogo de vacunas del almacén. */
public interface IVacunaBO {

    VacunaDTO registrar(VacunaDTO vacuna);

    VacunaDTO actualizar(VacunaDTO vacuna);

    void eliminar(int id);

    VacunaDTO buscarPorId(int id);

    List<VacunaDTO> listar();

    /** Busca por nombre comercial, fabricante o registro sanitario; con texto vacío devuelve todo. */
    List<VacunaDTO> buscar(String texto);
}
