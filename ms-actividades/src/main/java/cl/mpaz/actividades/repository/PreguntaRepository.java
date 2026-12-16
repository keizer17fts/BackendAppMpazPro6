package cl.mpaz.actividades.repository;

import cl.mpaz.actividades.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
    List<Pregunta> findByActividadIdOrderByOrdenAsc(Long actividadId);
}
