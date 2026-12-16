package cl.mpaz.contenidos.service;

import cl.mpaz.contenidos.dto.GestionDtos.*;
import cl.mpaz.contenidos.model.Asignatura;
import cl.mpaz.contenidos.repository.AsignaturaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class AsignaturaService {
    private final AsignaturaRepository repo;
    public AsignaturaService(AsignaturaRepository repo) {
        this.repo = repo;
    }

    private AsignaturaVista ver(Asignatura a) {
        return new AsignaturaVista(a.id, a.nombre, a.descripcion);
    }

    private Asignatura buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignatura no encontrada"));
    }

    @Transactional(readOnly = true)
    public List<AsignaturaVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public AsignaturaVista obtener(Long id) {
        return ver(buscar(id));
    }

    @Transactional
    public AsignaturaVista crear(AsignaturaDatos datos) {
        if (repo.findByNombreIgnoreCase(datos.nombre().trim()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe la asignatura");
        return ver(repo.save(new Asignatura(datos.nombre().trim(), datos.descripcion())));
    }

    @Transactional
    public AsignaturaVista actualizar(Long id, AsignaturaDatos datos) {
        Asignatura a = buscar(id);
        repo.findByNombreIgnoreCase(datos.nombre().trim()).ifPresent(otra -> {
                if (!otra.id.equals(id))
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe la asignatura");
            });
        a.nombre = datos.nombre().trim();
        a.descripcion = datos.descripcion();
        return ver(repo.save(a));
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
        repo.flush();
    }
}
