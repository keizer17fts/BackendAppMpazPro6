package cl.mpaz.contenidos.repository;

import cl.mpaz.contenidos.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UnidadRepository extends JpaRepository<Unidad, Long> {
    List<Unidad> findByAsignaturaNombreIgnoreCaseOrderByOrdenAsc(String nombre);
    Optional<Unidad> findByClave(String clave);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Unidad u where u.clave = :clave")
    Optional<Unidad> bloquearPorClave(@org.springframework.data.repository.query.Param("clave") String clave);
}
