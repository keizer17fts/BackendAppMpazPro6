package cl.mpaz.actividades.model;

import jakarta.persistence.*;

@Entity @Table(name = "respuestas") public class Respuesta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public Resultado resultado;
    @ManyToOne(optional = false, fetch = FetchType.EAGER) public Pregunta pregunta;
    public int alternativaIndice;
    public boolean correcta;
    public Respuesta() {
    }

    public Respuesta(Resultado r, Pregunta p, int i, boolean c) {
        resultado = r;
        pregunta = p;
        alternativaIndice = i;
        correcta = c;
    }
}
