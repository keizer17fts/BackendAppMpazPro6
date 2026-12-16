package cl.mpaz.actividades.repository;

import cl.mpaz.actividades.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AlternativaRepository extends JpaRepository<Alternativa, Long> {
    List<Alternativa> findByPreguntaIdOrderByIndiceAsc(Long preguntaId);
}
