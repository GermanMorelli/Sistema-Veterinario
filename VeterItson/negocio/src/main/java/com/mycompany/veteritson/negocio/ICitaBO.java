package com.mycompany.veteritson.negocio;

import dto.CitaDTO;
import java.util.List;
import java.time.LocalDate;

public interface ICitaBO {

    CitaDTO registrar(CitaDTO cita);

    /** Revisa que los datos de la cita sean válidos, sin guardarla (se usa antes de cobrarla). */
    void validar(CitaDTO cita);

    CitaDTO actualizar(CitaDTO cita);

    void eliminar(int id);

    CitaDTO buscarPorId(int id);

    List<CitaDTO> listar();

    List<CitaDTO> listarPorVeterinario(int idVet, LocalDate fecha);
}
