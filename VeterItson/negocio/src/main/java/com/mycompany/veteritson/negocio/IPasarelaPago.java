package com.mycompany.veteritson.negocio;

/**
 * Servicio externo que cobra los pagos. La implementación real es {@link PasarelaStripe};
 * al ser una interfaz, PagoBO se puede probar sin conectarse a Stripe.
 */
public interface IPasarelaPago {

    /** Datos de una sesión de cobro: su identificador y la página donde se paga. */
    record SesionPago(String id, String url) {
    }

    /**
     * Crea una sesión de cobro.
     *
     * @param descripcion texto que verá quien paga
     * @param centavos    monto en centavos (350.00 MXN = 35000)
     * @param moneda      código ISO de la moneda, por ejemplo "mxn"
     * @param referencia  identificador interno del pago
     */
    SesionPago crearSesion(String descripcion, long centavos, String moneda, String referencia);

    /** Indica si la sesión indicada ya se pagó. */
    boolean estaPagada(String idSesion);

    /** Cierra una sesión que no se pagó para que ya no se pueda pagar. */
    void expirar(String idSesion);

    /** Devuelve al cliente el dinero de una sesión pagada. */
    void reembolsar(String idSesion);

    /** Libera los recursos de la pasarela al cerrar la aplicación. */
    void cerrar();
}
