package cl.mpaz.actividades.model;

import jakarta.persistence.*;

@Entity @Table(name = "alternativas") public class Alternativa {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public Pregunta pregunta;
    @Column(nullable = false, length = 900) public String texto;
    public int indice;
    public boolean correcta;
    public Alternativa() {
    }

    public Alternativa(Pregunta p, String t, int i, boolean c) {
        pregunta = p;
        texto = t;
        indice = i;
        correcta = c;
    }
}
