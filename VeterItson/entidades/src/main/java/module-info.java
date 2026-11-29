/** Módulo con los objetos del dominio compartidos por las demás capas. */
module veteritson.entidades {
    requires jakarta.persistence;
    // Hibernate genera clases proxy dentro de este módulo y estas deben poder leer a Hibernate.
    requires static org.hibernate.orm.core;

    exports com.mycompany.veteritson.entidades;
    // Hibernate necesita acceso por reflexión a los atributos de las entidades.
    opens com.mycompany.veteritson.entidades;
}
