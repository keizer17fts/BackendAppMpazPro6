package cl.mpaz.contenidos.repository;

import cl.mpaz.contenidos.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ObjetivoRepository extends JpaRepository<ObjetivoAprendizaje, Long> {
    List<ObjetivoAprendizaje> findByUnidadClaveOrderByIdAsc(String clave);
}
