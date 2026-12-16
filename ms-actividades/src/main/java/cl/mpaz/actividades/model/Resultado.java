package cl.mpaz.actividades.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "resultados")
public class Resultado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    public Actividad actividad;
    @Column(nullable = false, length = 70)
    public String usuarioNombre;
    public int puntaje;
    public int total;
    @Column(nullable = false)
    public Instant fecha = Instant.now();
    public Boolean validado = false;
    @Column(length = 70)
    public String docenteValidador;
    public Instant fechaValidacion;
    public Resultado() {
    }

    public Resultado(Actividad actividad, String nombre, int puntaje, int total) {
        this.actividad = actividad;
        this.usuarioNombre = nombre;
        this.puntaje = puntaje;
        this.total = total;
    }
}
