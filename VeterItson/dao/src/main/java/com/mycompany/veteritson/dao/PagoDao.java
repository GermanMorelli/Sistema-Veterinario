package com.mycompany.veteritson.dao;

import com.mycompany.veteritson.entidades.Aplicacion;
import com.mycompany.veteritson.entidades.Cita;
import com.mycompany.veteritson.entidades.Pago;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class PagoDao implements IPagoDao {

    private final EntityManager entityManager;

    public PagoDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Pago guardar(Pago pago) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            entityManager.persist(pago);
            transaccion.commit();
            return pago;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public Pago actualizar(Pago pago) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            Pago pagoActualizado = entityManager.merge(pago);
            transaccion.commit();
            return pagoActualizado;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public Pago buscarPorId(int id) {
        return entityManager.find(Pago.class, id);
    }

    @Override
    public Pago buscarPorCita(int idCita) {
        List<Pago> pagos = entityManager.createQuery(
                "SELECT p FROM Pago p WHERE p.idCita = :idCita", Pago.class)
                .setParameter("idCita", idCita)
                .getResultList();
        return pagos.isEmpty() ? null : pagos.get(0);
    }

    @Override
    public Pago buscarPorAplicacion(int idAplicacion) {
        List<Pago> pagos = entityManager.createQuery(
                "SELECT p FROM Pago p WHERE p.idAplicacion = :idAplicacion", Pago.class)
                .setParameter("idAplicacion", idAplicacion)
                .getResultList();
        return pagos.isEmpty() ? null : pagos.get(0);
    }

    @Override
    public Pago buscarPorSesion(String stripeSesionId) {
        List<Pago> pagos = entityManager.createQuery(
                "SELECT p FROM Pago p WHERE p.stripeSesionId = :sesion", Pago.class)
                .setParameter("sesion", stripeSesionId)
                .getResultList();
        return pagos.isEmpty() ? null : pagos.get(0);
    }

    @Override
    public Pago registrarCitaPagada(Cita cita, Pago pago) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            entityManager.persist(cita);
            pago.setIdCita(cita.getIdCita());
            entityManager.persist(pago);
            transaccion.commit();
            return pago;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public Pago registrarAplicacionPagada(Aplicacion aplicacion, Pago pago) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            if (Aplicacion.APLICADA.equals(aplicacion.getEstado())) {
                AplicacionDao.descontarExistencia(entityManager, aplicacion.getIdVacuna());
            }
            entityManager.persist(aplicacion);
            pago.setIdAplicacion(aplicacion.getIdAplicacion());
            entityManager.persist(pago);
            transaccion.commit();
            return pago;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public List<Pago> listar() {
        return entityManager.createQuery(
                "SELECT p FROM Pago p ORDER BY p.fechaCreacion DESC", Pago.class)
                .getResultList();
    }
}
