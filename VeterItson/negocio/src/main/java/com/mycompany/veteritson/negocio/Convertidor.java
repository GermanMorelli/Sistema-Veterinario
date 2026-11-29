package com.mycompany.veteritson.negocio;

import com.mycompany.veteritson.entidades.Aplicacion;
import com.mycompany.veteritson.entidades.Cartilla;
import com.mycompany.veteritson.entidades.Cita;
import com.mycompany.veteritson.entidades.Cliente;
import com.mycompany.veteritson.entidades.Mascota;
import com.mycompany.veteritson.entidades.Pago;
import com.mycompany.veteritson.entidades.Vacuna;
import com.mycompany.veteritson.entidades.Veterinario;
import dto.AplicacionDTO;
import dto.CartillaDTO;
import dto.CitaDTO;
import dto.ClienteDTO;
import dto.MascotaDTO;
import dto.PagoDTO;
import dto.VacunaDTO;
import dto.VeterinarioDTO;
import java.util.ArrayList;

/**
 * Convierte entre entidades (uso interno de negocio y persistencia) y DTOs
 * (lo único que recibe y entrega la capa de presentación).
 */
final class Convertidor {

    private Convertidor() {
    }

    // ---------------- Cliente ----------------
    static ClienteDTO aDTO(Cliente c) {
        return c == null ? null : new ClienteDTO(c.getIdCliente(), c.getNombre(), c.getTelefono(), c.getCorreo());
    }

    static Cliente aEntidad(ClienteDTO d) {
        if (d == null) {
            return null;
        }
        Cliente c = new Cliente(d.getNombre(), d.getTelefono(), d.getCorreo());
        c.setIdCliente(d.getIdCliente());
        return c;
    }

    // ---------------- Mascota ----------------
    static MascotaDTO aDTO(Mascota m) {
        return m == null ? null : new MascotaDTO(m.getIdMascota(), m.getIdCliente(), m.getNombre(), m.getEspecie(),
                m.getRaza(), m.getSexo(), m.getPeso(), m.getImagen());
    }

    static Mascota aEntidad(MascotaDTO d) {
        if (d == null) {
            return null;
        }
        Mascota m = new Mascota(d.getIdCliente(), d.getNombre(), d.getEspecie(), d.getRaza(), d.getSexo(),
                d.getPeso(), d.getImagen());
        m.setIdMascota(d.getIdMascota());
        return m;
    }

    // ---------------- Veterinario ----------------
    static VeterinarioDTO aDTO(Veterinario v) {
        if (v == null) {
            return null;
        }
        VeterinarioDTO d = new VeterinarioDTO(v.getIdVeterinario(), v.getNombre(), v.getTelefono(), v.getCorreo(),
                v.getCedula());
        d.setDiasDisponible(new ArrayList<>(v.getDiasDisponible()));
        return d;
    }

    static Veterinario aEntidad(VeterinarioDTO d) {
        if (d == null) {
            return null;
        }
        Veterinario v = new Veterinario(d.getNombre(), d.getTelefono(), d.getCorreo(), d.getCedula(),
                d.getDiasDisponible() == null ? new ArrayList<>() : new ArrayList<>(d.getDiasDisponible()));
        v.setIdVeterinario(d.getIdVeterinario());
        return v;
    }

    // ---------------- Cita ----------------
    static CitaDTO aDTO(Cita c) {
        return c == null ? null : new CitaDTO(c.getIdCita(), c.getIdCliente(), c.getIdMascota(), c.getIdVeterinario(),
                c.getFecha(), c.getHora(), c.getMotivo(), c.getEstado());
    }

    static Cita aEntidad(CitaDTO d) {
        if (d == null) {
            return null;
        }
        Cita c = new Cita(d.getIdCliente(), d.getIdMascota(), d.getIdVeterinario(), d.getFecha(), d.getHora(),
                d.getMotivo(), d.getEstado());
        c.setIdCita(d.getIdCita());
        return c;
    }

    // ---------------- Cartilla ----------------
    static CartillaDTO aDTO(Cartilla c) {
        return c == null ? null : new CartillaDTO(c.getIdCartilla(), c.getIdMascota(), c.getFechaCreacion());
    }

    static Cartilla aEntidad(CartillaDTO d) {
        if (d == null) {
            return null;
        }
        Cartilla c = new Cartilla(d.getIdMascota(), d.getFechaCreacion());
        c.setIdCartilla(d.getIdCartilla());
        return c;
    }

    // ---------------- Vacuna (catálogo) ----------------
    static VacunaDTO aDTO(Vacuna v) {
        return v == null ? null : new VacunaDTO(v.getIdVacuna(), v.getNombreComercial(), v.getFabricante(),
                v.getRegistroSanitario(), v.getPresentacion(), v.getExistencias(), v.getPrecio());
    }

    static Vacuna aEntidad(VacunaDTO d) {
        if (d == null) {
            return null;
        }
        Vacuna v = new Vacuna(d.getNombreComercial(), d.getFabricante(), d.getRegistroSanitario(),
                d.getPresentacion(), d.getExistencias(), d.getPrecio());
        v.setIdVacuna(d.getIdVacuna());
        return v;
    }

    // ---------------- Aplicacion ----------------
    static AplicacionDTO aDTO(Aplicacion a) {
        return a == null ? null : new AplicacionDTO(a.getIdAplicacion(), a.getIdCartilla(), a.getIdVacuna(),
                a.getFechaAplicacion(), a.getLote(), a.getEstado());
    }

    static Aplicacion aEntidad(AplicacionDTO d) {
        if (d == null) {
            return null;
        }
        Aplicacion a = new Aplicacion(d.getIdCartilla(), d.getIdVacuna(), d.getFechaAplicacion(), d.getLote(),
                d.getEstado());
        a.setIdAplicacion(d.getIdAplicacion());
        return a;
    }

    // ---------------- Pago (solo salida: los pagos los crea y modifica PagoBO) ----------------
    static PagoDTO aDTO(Pago p) {
        if (p == null) {
            return null;
        }
        PagoDTO d = new PagoDTO();
        d.setIdPago(p.getIdPago());
        d.setConcepto(p.getConcepto());
        d.setIdCita(p.getIdCita());
        d.setIdAplicacion(p.getIdAplicacion());
        d.setDescripcion(p.getDescripcion());
        d.setMonto(p.getMonto());
        d.setMoneda(p.getMoneda());
        d.setEstado(p.getEstado());
        d.setStripeSesionId(p.getStripeSesionId());
        d.setFechaCreacion(p.getFechaCreacion());
        d.setFechaPago(p.getFechaPago());
        return d;
    }
}
