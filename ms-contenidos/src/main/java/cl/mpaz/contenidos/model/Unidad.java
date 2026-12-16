package cl.mpaz.contenidos.model;

import jakarta.persistence.*;

@Entity @Table(name = "unidades") public class Unidad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public Asignatura asignatura;
    @Column(unique = true, nullable = false) public String clave;
    @Column(nullable = false) public String nombre;
    public int orden;
    @Column(nullable = false) public String estado = "Borrador";
    public Unidad() {
    }

    public Unidad(Asignatura a, String c, String n, int o, String e) {
        asignatura = a;
        clave = c;
        nombre = n;
        orden = o;
        estado = e;
    }
}
