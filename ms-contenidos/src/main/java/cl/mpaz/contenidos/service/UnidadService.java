package cl.mpaz.contenidos.service;

import cl.mpaz.contenidos.dto.GestionDtos.*;
import cl.mpaz.contenidos.model.Asignatura;
import cl.mpaz.contenidos.model.Unidad;
import cl.mpaz.contenidos.repository.AsignaturaRepository;
import cl.mpaz.contenidos.repository.UnidadRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class UnidadService {
    private final UnidadRepository repo;
    private final AsignaturaRepository asignaturas;
    public UnidadService(UnidadRepository repo, AsignaturaRepository asignaturas) {
        this.repo = repo;
        this.asignaturas = asignaturas;
    }

    private UnidadVista ver(Unidad u) {
        return new UnidadVista(u.id, u.asignatura.id, u.clave, u.nombre, u.orden, u.estado);
    }

    private Unidad buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada"));
    }

    private Asignatura asignatura(Long id) {
        return asignaturas.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignatura no encontrada"));
    }

    private void editable(Unidad u) {
        if ("Autorizado".equalsIgnoreCase(u.estado))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La unidad autorizada no se puede editar");
    }

    @Transactional(readOnly = true)
    public List<UnidadVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public UnidadVista obtener(Long id) {
        return ver(buscar(id));
    }

    @Transactional
    public UnidadVista crear(UnidadDatos datos) {
        if (repo.findByClave(datos.clave().trim()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La clave ya existe");
        Unidad u = new Unidad(asignatura(datos.asignaturaId()), datos.clave().trim(),
            datos.nombre().trim(), datos.orden(), "Borrador");
        return ver(repo.save(u));
    }

    @Transactional
    public UnidadVista actualizar(Long id, UnidadDatos datos) {
        Unidad u = buscar(id);
        editable(u);
        repo.findByClave(datos.clave().trim()).ifPresent(otra -> {
                if (!otra.id.equals(id))
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "La clave ya existe");
            });
        u.asignatura = asignatura(datos.asignaturaId());
        u.clave = datos.clave().trim();
        u.nombre = datos.nombre().trim();
        u.orden = datos.orden();
        return ver(repo.save(u));
    }

    @Transactional
    public void eliminar(Long id) {
        Unidad u = buscar(id);
        editable(u);
        repo.delete(u);
        repo.flush();
    }
}
