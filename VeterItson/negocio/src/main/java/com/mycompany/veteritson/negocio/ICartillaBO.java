package com.mycompany.veteritson.negocio;

import dto.CartillaDTO;
import java.util.List;

public interface ICartillaBO {

    CartillaDTO registrar(CartillaDTO cartilla);

    CartillaDTO actualizar(CartillaDTO cartilla);

    void eliminar(int id);

    CartillaDTO buscarPorId(int id);

    List<CartillaDTO> listar();

    CartillaDTO buscarPorMascota(int idMascota);
}
