package com.mycompany.veteritson.dao;

import com.mycompany.veteritson.entidades.Cita;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.List;

public class CitaDao implements ICitaDao {

    private final EntityManager entityManager;

    public CitaDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Cita guardar(Cita cita) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            entityManager.persist(cita);
            transaccion.commit();
            return cita;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public Cita actualizar(Cita cita) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            Cita citaActualizada = entityManager.merge(cita);
            transaccion.commit();
            return citaActualizada;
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
            Cita cita = entityManager.find(Cita.class, id);
            if (cita != null) {
                entityManager.remove(cita);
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
    public Cita buscarPorId(int id) {
        return entityManager.find(Cita.class, id);
    }

    @Override
    public List<Cita> listarPorVeterinario(int idVet, LocalDate fecha) {
        return entityManager.createQuery(
                "SELECT c FROM Cita c WHERE c.idVeterinario = :idVet "
                + "AND c.fecha = :fecha", Cita.class)
                .setParameter("idVet", idVet)
                .setParameter("fecha", fecha)
                .getResultList();
    }

    @Override
    public List<Cita> listar() {
        return entityManager.createQuery("SELECT c FROM Cita c", Cita.class)
                .getResultList();
    }
}
