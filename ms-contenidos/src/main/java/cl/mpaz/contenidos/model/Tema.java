package cl.mpaz.contenidos.model;

import jakarta.persistence.*;

@Entity @Table(name = "temas") public class Tema {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public Unidad unidad;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public ObjetivoAprendizaje objetivo;
    @Column(nullable = false) public String titulo;
    @Column(length = 4000, nullable = false) public String explicacion;
    @Column(length = 2000) public String ejemplo;
    @Column(length = 2000) public String desafio;
    public int orden;
    public Tema() {
    }

    public Tema(Unidad u, ObjetivoAprendizaje oa, String t, String ex, String ej, String d, int o) {
        unidad = u;
        objetivo = oa;
        titulo = t;
        explicacion = ex;
        ejemplo = ej;
        desafio = d;
        orden = o;
    }
}
