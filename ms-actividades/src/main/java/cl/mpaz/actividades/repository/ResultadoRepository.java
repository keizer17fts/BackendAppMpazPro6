package cl.mpaz.actividades.repository;

import cl.mpaz.actividades.model.Resultado;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultadoRepository extends JpaRepository<Resultado, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select r from Resultado r where r.id = :id")
    Optional<Resultado> bloquear(@org.springframework.data.repository.query.Param("id") Long id);
    List<Resultado> findByUsuarioNombreIgnoreCaseOrderByFechaDesc(String usuarioNombre);
    List<Resultado> findAllByOrderByFechaDesc();
    long countByActividadId(Long actividadId);
    long countByUsuarioNombreIgnoreCaseAndActividadId(String usuarioNombre, Long actividadId);
    long countByUsuarioNombreIgnoreCaseAndActividadIdAndIdLessThanEqual(String usuarioNombre, Long actividadId, Long id);
}
