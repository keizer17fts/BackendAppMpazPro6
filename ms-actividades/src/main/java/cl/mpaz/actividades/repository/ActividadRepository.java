package cl.mpaz.actividades.repository;

import cl.mpaz.actividades.model.Actividad;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ActividadRepository extends JpaRepository<Actividad, Long> {
    Optional<Actividad> findByUnidadClave(String clave);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Actividad a where a.unidadClave = :clave")
    Optional<Actividad> bloquearPorClave(@Param("clave") String clave);
}
