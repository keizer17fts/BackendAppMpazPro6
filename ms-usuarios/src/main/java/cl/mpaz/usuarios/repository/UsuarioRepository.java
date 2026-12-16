package cl.mpaz.usuarios.repository;

import cl.mpaz.usuarios.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByNombreUsuarioIgnoreCase(String nombre);
    boolean existsByNombreUsuarioIgnoreCase(String nombre);
}
