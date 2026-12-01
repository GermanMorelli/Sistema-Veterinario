package com.mycompany.veteritson.negocio;

import dto.ClienteDTO;
import java.util.List;

public interface IClienteBO {

    ClienteDTO registrar(ClienteDTO cliente);

    ClienteDTO actualizar(ClienteDTO cliente);

    void eliminar(int id);

    ClienteDTO buscarPorId(int id);

    List<ClienteDTO> listar();
}
