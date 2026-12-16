package cl.mpaz.contenidos.model;

import jakarta.persistence.*;

@Entity @Table(name = "objetivos") public class ObjetivoAprendizaje {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public Unidad unidad;
    @Column(nullable = false) public String codigo;
    public ObjetivoAprendizaje() {
    }

    public ObjetivoAprendizaje(Unidad u, String c) {
        unidad = u;
        codigo = c;
    }
}
