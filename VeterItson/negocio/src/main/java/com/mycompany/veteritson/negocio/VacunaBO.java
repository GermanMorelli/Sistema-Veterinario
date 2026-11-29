package com.mycompany.veteritson.negocio;

import com.mycompany.veteritson.dao.IVacunaDao;
import com.mycompany.veteritson.entidades.Vacuna;
import dto.VacunaDTO;
import java.util.List;
import java.util.Objects;

/**
 * Reglas del catálogo de vacunas del almacén.
 *
 * @author Mario
 */
public class VacunaBO implements IVacunaBO {

    private final IVacunaDao vacunaDao;

    public VacunaBO(IVacunaDao vacunaDao) {
        this.vacunaDao = Objects.requireNonNull(
                vacunaDao, "La DAO de vacunas es requerida.");
    }

    @Override
    public VacunaDTO registrar(VacunaDTO datos) {
        Vacuna vacuna = Convertidor.aEntidad(datos);
        validarDatos(vacuna);
        return Convertidor.aDTO(vacunaDao.guardar(vacuna));
    }

    @Override
    public VacunaDTO actualizar(VacunaDTO datos) {
        Vacuna vacuna = Convertidor.aEntidad(datos);
        if (vacuna == null || vacuna.getIdVacuna() <= 0) {
            throw new IllegalArgumentException("La vacuna debe tener un ID válido.");
        }
        validarDatos(vacuna);
        return Convertidor.aDTO(vacunaDao.actualizar(vacuna));
    }

    @Override
    public void eliminar(int id) {
        validarId(id);
        vacunaDao.eliminar(id);
    }

    @Override
    public VacunaDTO buscarPorId(int id) {
        validarId(id);
        return Convertidor.aDTO(vacunaDao.buscarPorId(id));
    }

    @Override
    public List<VacunaDTO> listar() {
        return vacunaDao.listar().stream().map(Convertidor::aDTO).toList();
    }

    @Override
    public List<VacunaDTO> buscar(String texto) {
        List<Vacuna> encontradas = texto == null || texto.isBlank() ? vacunaDao.listar() : vacunaDao.buscar(texto);
        return encontradas.stream().map(Convertidor::aDTO).toList();
    }

    private void validarDatos(Vacuna vacuna) {
        if (vacuna == null) {
            throw new IllegalArgumentException("La vacuna no puede ser null.");
        }
        if (vacuna.getNombreComercial() == null || vacuna.getNombreComercial().isBlank()) {
            throw new IllegalArgumentException("El nombre comercial es obligatorio.");
        }
        if (vacuna.getFabricante() == null || vacuna.getFabricante().isBlank()) {
            throw new IllegalArgumentException("El nombre del fabricante es obligatorio.");
        }
        if (vacuna.getRegistroSanitario() == null || vacuna.getRegistroSanitario().isBlank()) {
            throw new IllegalArgumentException("El registro sanitario es obligatorio.");
        }
        if (vacuna.getPresentacion() == null || vacuna.getPresentacion().isBlank()) {
            throw new IllegalArgumentException("La presentación es obligatoria.");
        }
        if (vacuna.getExistencias() < 0) {
            throw new IllegalArgumentException("Las existencias no pueden ser negativas.");
        }
        if (!Double.isFinite(vacuna.getPrecio()) || vacuna.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }
}
