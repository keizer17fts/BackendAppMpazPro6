package cl.mpaz.contenidos.model;

import jakarta.persistence.*;

@Entity @Table(name = "asignaturas") public class Asignatura {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false, unique = true) public String nombre;
    public String descripcion;
    public Asignatura() {
    }

    public Asignatura(String n, String d) {
        nombre = n;
        descripcion = d;
    }
}
