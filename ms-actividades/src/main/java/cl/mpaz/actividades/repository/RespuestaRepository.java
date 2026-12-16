package cl.mpaz.actividades.repository;

import cl.mpaz.actividades.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
    List<Respuesta> findByResultadoId(Long resultadoId);
}
