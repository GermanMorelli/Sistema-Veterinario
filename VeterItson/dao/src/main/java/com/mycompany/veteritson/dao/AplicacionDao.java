package com.mycompany.veteritson.dao;

import com.mycompany.veteritson.entidades.Aplicacion;
import com.mycompany.veteritson.entidades.Vacuna;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import java.util.List;

public class AplicacionDao implements IAplicacionDao {

    private final EntityManager entityManager;

    public AplicacionDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Aplicacion guardar(Aplicacion aplicacion) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            entityManager.persist(aplicacion);
            transaccion.commit();
            return aplicacion;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public Aplicacion guardarDescontandoExistencia(Aplicacion aplicacion) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            descontarExistencia(entityManager, aplicacion.getIdVacuna());
            entityManager.persist(aplicacion);
            transaccion.commit();
            return aplicacion;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    /**
     * Resta una dosis de la vacuna del catálogo dentro de la transacción activa.
     * Bloquea el renglón para que dos aplicaciones no gasten la misma dosis.
     */
    static void descontarExistencia(EntityManager entityManager, int idVacuna) {
        Vacuna vacuna = entityManager.find(Vacuna.class, idVacuna, LockModeType.PESSIMISTIC_WRITE);
        if (vacuna == null) {
            throw new IllegalArgumentException("La vacuna no existe en el catálogo.");
        }
        entityManager.refresh(vacuna, LockModeType.PESSIMISTIC_WRITE);
        if (vacuna.getExistencias() <= 0) {
            throw new IllegalArgumentException("No hay existencias de " + vacuna.getNombreComercial()
                    + ". Agrega más desde la sección Vacunas.");
        }
        vacuna.setExistencias(vacuna.getExistencias() - 1);
    }

    @Override
    public Aplicacion actualizar(Aplicacion aplicacion) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            Aplicacion aplicacionActualizada = entityManager.merge(aplicacion);
            transaccion.commit();
            return aplicacionActualizada;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public void eliminar(int id) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            Aplicacion aplicacion = entityManager.find(Aplicacion.class, id);
            if (aplicacion != null) {
                entityManager.remove(aplicacion);
            }
            transaccion.commit();
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public Aplicacion buscarPorId(int id) {
        return entityManager.find(Aplicacion.class, id);
    }

    @Override
    public List<Aplicacion> listar() {
        return entityManager.createQuery("SELECT a FROM Aplicacion a", Aplicacion.class)
                .getResultList();
    }

    @Override
    public List<Aplicacion> listarPorCartilla(int idCartilla) {
        return entityManager.createQuery(
                "SELECT a FROM Aplicacion a WHERE a.idCartilla = :idCartilla", Aplicacion.class)
                .setParameter("idCartilla", idCartilla)
                .getResultList();
    }
}
