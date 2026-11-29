package com.mycompany.veteritson.negocio;

import dto.VeterinarioDTO;
import java.util.List;

public interface IVeterinarioBO {

    VeterinarioDTO registrar(VeterinarioDTO veterinario);

    VeterinarioDTO actualizar(VeterinarioDTO veterinario);

    void eliminar(int id);

    VeterinarioDTO buscarPorId(int id);

    List<VeterinarioDTO> listar();
}
