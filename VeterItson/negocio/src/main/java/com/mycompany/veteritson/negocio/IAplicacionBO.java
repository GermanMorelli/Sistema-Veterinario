package com.mycompany.veteritson.negocio;

import dto.AplicacionDTO;
import java.util.List;

/** Reglas para aplicar vacunas del catálogo a las mascotas (renglones de la cartilla). */
public interface IAplicacionBO {

    /**
     * Registra la aplicación. Si su estado es "Aplicada" descuenta una existencia
     * de la vacuna del catálogo; si no hay existencias, no se registra.
     */
    AplicacionDTO registrar(AplicacionDTO aplicacion);

    /**
     * Revisa que la aplicación sea válida sin guardarla (se usa antes de cobrarla):
     * datos completos, vacuna existente y, si es "Aplicada", que haya existencias.
     */
    void validar(AplicacionDTO aplicacion);

    AplicacionDTO buscarPorId(int id);

    List<AplicacionDTO> listar();

    List<AplicacionDTO> listarPorCartilla(int idCartilla);
}
