package dto;

/**
 * Vacuna del catálogo del almacén.
 *
 * @author DANIEL
 */
public class VacunaDTO {

    private int idVacuna;
    private String nombreComercial;
    private String fabricante;
    private String registroSanitario;
    private String presentacion;
    private int existencias;
    private double precio;

    public VacunaDTO() {
    }

    public VacunaDTO(int idVacuna, String nombreComercial, String fabricante, String registroSanitario,
            String presentacion, int existencias, double precio) {
        this.idVacuna = idVacuna;
        this.nombreComercial = nombreComercial;
        this.fabricante = fabricante;
        this.registroSanitario = registroSanitario;
        this.presentacion = presentacion;
        this.existencias = existencias;
        this.precio = precio;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public void setIdVacuna(int idVacuna) {
        this.idVacuna = idVacuna;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    public String getRegistroSanitario() {
        return registroSanitario;
    }

    public void setRegistroSanitario(String registroSanitario) {
        this.registroSanitario = registroSanitario;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public int getExistencias() {
        return existencias;
    }

    public void setExistencias(int existencias) {
        this.existencias = existencias;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }
}
