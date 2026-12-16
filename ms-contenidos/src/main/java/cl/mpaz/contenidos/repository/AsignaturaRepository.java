package cl.mpaz.contenidos.repository;

import cl.mpaz.contenidos.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AsignaturaRepository extends JpaRepository<Asignatura, Long> {
    Optional<Asignatura> findByNombreIgnoreCase(String nombre);
}
