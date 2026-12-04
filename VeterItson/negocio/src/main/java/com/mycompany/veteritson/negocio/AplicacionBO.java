package com.mycompany.veteritson.negocio;

import com.mycompany.veteritson.dao.IAplicacionDao;
import com.mycompany.veteritson.dao.IVacunaDao;
import com.mycompany.veteritson.entidades.Aplicacion;
import com.mycompany.veteritson.entidades.Vacuna;
import dto.AplicacionDTO;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class AplicacionBO implements IAplicacionBO {

    private static final Set<String> ESTADOS =
            Set.of(Aplicacion.APLICADA, Aplicacion.PENDIENTE, Aplicacion.CANCELADA);

    private final IAplicacionDao aplicacionDao;
    private final IVacunaDao vacunaDao;

    public AplicacionBO(IAplicacionDao aplicacionDao, IVacunaDao vacunaDao) {
        this.aplicacionDao = Objects.requireNonNull(aplicacionDao, "La DAO de aplicaciones es requerida.");
        this.vacunaDao = Objects.requireNonNull(vacunaDao, "La DAO de vacunas es requerida.");
    }

    @Override
    public AplicacionDTO registrar(AplicacionDTO datos) {
        Aplicacion aplicacion = Convertidor.aEntidad(datos);
        revisar(aplicacion);
        // Solo una vacuna realmente aplicada gasta una dosis del almacén
        if (Aplicacion.APLICADA.equals(aplicacion.getEstado())) {
            return Convertidor.aDTO(aplicacionDao.guardarDescontandoExistencia(aplicacion));
        }
        return Convertidor.aDTO(aplicacionDao.guardar(aplicacion));
    }

    @Override
    public void validar(AplicacionDTO datos) {
        revisar(Convertidor.aEntidad(datos));
    }

    /** Datos completos, vacuna existente y, si es "Aplicada", que haya existencias. */
    private void revisar(Aplicacion aplicacion) {
        validarDatos(aplicacion);
        Vacuna vacuna = vacunaDao.buscarPorId(aplicacion.getIdVacuna());
        if (vacuna == null) {
            throw new IllegalArgumentException("La vacuna no existe en el catálogo.");
        }
        if (Aplicacion.APLICADA.equals(aplicacion.getEstado()) && vacuna.getExistencias() <= 0) {
            throw new IllegalArgumentException("No hay existencias de " + vacuna.getNombreComercial()
                    + ". Agrega más desde la sección Vacunas.");
        }
    }

    @Override
    public AplicacionDTO buscarPorId(int id) {
        validarId(id);
        return Convertidor.aDTO(aplicacionDao.buscarPorId(id));
    }

    @Override
    public List<AplicacionDTO> listar() {
        return aplicacionDao.listar().stream().map(Convertidor::aDTO).toList();
    }

    @Override
    public List<AplicacionDTO> listarPorCartilla(int idCartilla) {
        validarId(idCartilla);
        return aplicacionDao.listarPorCartilla(idCartilla).stream().map(Convertidor::aDTO).toList();
    }

    private void validarDatos(Aplicacion aplicacion) {
        if (aplicacion == null) {
            throw new IllegalArgumentException("La aplicación no puede ser null.");
        }
        if (aplicacion.getIdCartilla() <= 0) {
            throw new IllegalArgumentException("La aplicación debe tener una cartilla válida.");
        }
        if (aplicacion.getIdVacuna() <= 0) {
            throw new IllegalArgumentException("Selecciona la vacuna del catálogo.");
        }
        if (aplicacion.getFechaAplicacion() == null) {
            throw new IllegalArgumentException("La fecha de aplicación es obligatoria.");
        }
        if (aplicacion.getLote() == null || aplicacion.getLote().isBlank()) {
            throw new IllegalArgumentException("El lote es obligatorio.");
        }
        if (aplicacion.getEstado() == null || !ESTADOS.contains(aplicacion.getEstado())) {
            throw new IllegalArgumentException("El estado debe ser Aplicada, Pendiente o Cancelada.");
        }
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }
}
