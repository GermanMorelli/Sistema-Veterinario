package com.mycompany.veteritson.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;


public final class ConexionBD {

    private static final String UNIDAD_PERSISTENCIA = "veteritsonPU";

    private static EntityManagerFactory fabrica;
    private static EntityManager entityManager;

    private ConexionBD() {
    }

    /** Devuelve el EntityManager compartido por la aplicación (lo crea la primera vez). */
    public static synchronized EntityManager obtenerEntityManager() {
        if (entityManager == null || !entityManager.isOpen()) {
            if (fabrica == null) {
                fabrica = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA, leerConfiguracion());
            }
            entityManager = fabrica.createEntityManager();
        }
        return entityManager;
    }

    /** Cierra la conexión al terminar la aplicación. */
    public static synchronized void cerrar() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
        entityManager = null;
        fabrica = null;
    }

    private static Map<String, String> leerConfiguracion() {
        Properties archivo = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (entrada != null) {
                archivo.load(entrada);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties", e);
        }

        return Map.of(
                "jakarta.persistence.jdbc.url",
                valor("DB_URL", archivo, "db.url", "jdbc:mysql://localhost:3306/veteritson"),
                "jakarta.persistence.jdbc.user",
                valor("DB_USUARIO", archivo, "db.usuario", "root"),
                "jakarta.persistence.jdbc.password",
                valor("DB_CONTRASENIA", archivo, "db.contrasenia", ""));
    }

    private static String valor(String variableEntorno, Properties archivo, String clave, String porDefecto) {
        String valor = System.getenv(variableEntorno);
        if (valor != null && !valor.isBlank()) {
            return valor;
        }
        return archivo.getProperty(clave, porDefecto).trim();
    }
}
