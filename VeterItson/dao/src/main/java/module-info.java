module veteritson.dao {
    requires veteritson.entidades;
    requires transitive jakarta.persistence;
    // Hibernate implementa JPA; se requiere para que se cargue al ejecutar.
    requires org.hibernate.orm.core;
    exports com.mycompany.veteritson.dao;
}
