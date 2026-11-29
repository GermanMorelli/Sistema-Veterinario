package dto;

/**
 * Cobro abierto en Stripe Checkout que todavía no se registra en el sistema.
 * La cita o la vacuna solo se guardan cuando Stripe confirma el pago.
 */
public class CobroDTO {

    private String idSesion;
    private String url;
    private String descripcion;
    private double monto;

    public CobroDTO() {
    }

    public CobroDTO(String idSesion, String url, String descripcion, double monto) {
        this.idSesion = idSesion;
        this.url = url;
        this.descripcion = descripcion;
        this.monto = monto;
    }

    public String getIdSesion() {
        return idSesion;
    }

    public void setIdSesion(String idSesion) {
        this.idSesion = idSesion;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }
}
