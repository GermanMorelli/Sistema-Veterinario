package com.mycompany.veteritson.negocio;

import com.mycompany.veteritson.dao.AplicacionDao;
import com.mycompany.veteritson.dao.CartillaDao;
import com.mycompany.veteritson.dao.CitaDao;
import com.mycompany.veteritson.dao.ClienteDao;
import com.mycompany.veteritson.dao.ConexionBD;
import com.mycompany.veteritson.dao.MascotaDao;
import jakarta.persistence.EntityManager;
import com.mycompany.veteritson.dao.VacunaDao;
import com.mycompany.veteritson.dao.VeterinarioDao;

/**
 * Punto de acceso de la capa de presentación a la capa de negocio.
 * Arma cada BO con su DAO y la conexión compartida a la base de datos.
 */
public final class FabricaNegocio {

    private FabricaNegocio() {
    }

    /** Abre la conexión a la base de datos; lanza una excepción si no se puede conectar. */
    public static void iniciar() {
        ConexionBD.obtenerEntityManager();
    }

    /** Cierra la conexión a la base de datos. */
    public static void cerrar() {
        ConexionBD.cerrar();
    }

    public static IClienteBO clientes() {
        return new ClienteBO(new ClienteDao(ConexionBD.obtenerEntityManager()));
    }

    public static IMascotaBO mascotas() {
        return new MascotaBO(new MascotaDao(ConexionBD.obtenerEntityManager()));
    }

    public static IVeterinarioBO veterinarios() {
        return new VeterinarioBO(new VeterinarioDao(ConexionBD.obtenerEntityManager()));
    }

    public static ICitaBO citas() {
        return new CitaBO(new CitaDao(ConexionBD.obtenerEntityManager()));
    }

    public static ICartillaBO cartillas() {
        return new CartillaBO(new CartillaDao(ConexionBD.obtenerEntityManager()));
    }

    public static IAplicacionBO aplicaciones() {
        EntityManager em = ConexionBD.obtenerEntityManager();
        return new AplicacionBO(new AplicacionDao(em), new VacunaDao(em));
    }

    public static IVacunaBO vacunas() {
        return new VacunaBO(new VacunaDao(ConexionBD.obtenerEntityManager()));
    }
}
