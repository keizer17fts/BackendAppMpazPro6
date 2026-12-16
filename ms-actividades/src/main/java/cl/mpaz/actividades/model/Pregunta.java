package cl.mpaz.actividades.model;

import jakarta.persistence.*;

@Entity @Table(name = "preguntas") public class Pregunta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public Actividad actividad;
    @Column(nullable = false, length = 1000) public String enunciado;
    public String oa;
    public int orden;
    public Pregunta() {
    }

    public Pregunta(Actividad a, String e, String o, int ord) {
        actividad = a;
        enunciado = e;
        oa = o;
        orden = ord;
    }
}
