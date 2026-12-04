package com.mycompany.veteritson.negocio;

import dto.MascotaDTO;
import java.util.List;

public interface IMascotaBO {

    MascotaDTO registrar(MascotaDTO mascota);

    MascotaDTO actualizar(MascotaDTO mascota);

    void eliminar(int id);

    MascotaDTO buscarPorId(int id);

    List<MascotaDTO> listar();
}
