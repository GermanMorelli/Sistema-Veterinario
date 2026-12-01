package com.mycompany.veteritson.dao;

import com.mycompany.veteritson.entidades.Vacuna;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class VacunaDao implements IVacunaDao {

    private final EntityManager entityManager;

    public VacunaDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Vacuna guardar(Vacuna vacuna) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            entityManager.persist(vacuna);
            transaccion.commit();
            return vacuna;
        } catch (RuntimeException e) {
            if (transaccion.isActive()) {
                transaccion.rollback();
            }
            entityManager.clear();
            throw e;
        }
    }

    @Override
    public Vacuna actualizar(Vacuna vacuna) {
        EntityTransaction transaccion = entityManager.getTransaction();
        transaccion.begin();
        try {
            Vacuna vacunaActualizada = entityManager.merge(vacuna);
            transaccion.commit();
            return vacunaActualizada;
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
            Vacuna vacuna = entityManager.find(Vacuna.class, id);
            if (vacuna != null) {
                entityManager.remove(vacuna);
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
    public Vacuna buscarPorId(int id) {
        return entityManager.find(Vacuna.class, id);
    }

    @Override
    public List<Vacuna> listar() {
        return entityManager.createQuery(
                "SELECT v FROM Vacuna v ORDER BY v.nombreComercial", Vacuna.class)
                .getResultList();
    }

    @Override
    public List<Vacuna> buscar(String texto) {
        String patron = "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%";
        return entityManager.createQuery(
                "SELECT v FROM Vacuna v WHERE LOWER(v.nombreComercial) LIKE :patron "
                + "OR LOWER(v.fabricante) LIKE :patron OR LOWER(v.registroSanitario) LIKE :patron "
                + "ORDER BY v.nombreComercial", Vacuna.class)
                .setParameter("patron", patron)
                .getResultList();
    }
}
