package cl.mpaz.actividades.model;

import jakarta.persistence.*;

@Entity
@Table(name = "actividades")
public class Actividad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    // La clave es unica en H2; la prueba final usa la clave de unidad y la
    // practica usa "<clave>__T<n>" para conservar bases anteriores.
    @Column(nullable = false, unique = true)
    public String unidadClave;
    // Para el MER general: referencia logica a UNIDADES.CLAVE en ms-contenidos.
    public String unidadBase;
    @Column(nullable = false)
    public String titulo;
    @Column(length = 1500)
    public String instrucciones = "Lee cada pregunta y selecciona una alternativa.";
    public String tipo = "PRUEBA_FINAL";
    public Integer temaIndice;
    // Solo se aplica a pruebas finales; las practicas son ilimitadas.
    public Integer maxIntentos = 2;
    public Actividad() {
    }

    public Actividad(String clave, String titulo) {
        this.unidadClave = clave;
        this.titulo = titulo;
    }
}
