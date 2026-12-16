package cl.mpaz.contenidos.service;

import cl.mpaz.contenidos.dto.GestionDtos.*;
import cl.mpaz.contenidos.model.ObjetivoAprendizaje;
import cl.mpaz.contenidos.model.Unidad;
import cl.mpaz.contenidos.repository.ObjetivoRepository;
import cl.mpaz.contenidos.repository.UnidadRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ObjetivoService {
    private final ObjetivoRepository repo;
    private final UnidadRepository unidades;
    public ObjetivoService(ObjetivoRepository repo, UnidadRepository unidades) {
        this.repo = repo;
        this.unidades = unidades;
    }

    private ObjetivoVista ver(ObjetivoAprendizaje o) {
        return new ObjetivoVista(o.id, o.unidad.id, o.codigo);
    }

    private ObjetivoAprendizaje buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "OA no encontrado"));
    }

    private Unidad unidadEditable(Long id) {
        Unidad u = unidades.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada"));
        if ("Autorizado".equalsIgnoreCase(u.estado))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La unidad está autorizada");
        return u;
    }

    @Transactional(readOnly = true)
    public List<ObjetivoVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public ObjetivoVista obtener(Long id) {
        return ver(buscar(id));
    }

    @Transactional
    public ObjetivoVista crear(ObjetivoDatos datos) {
        return ver(repo.save(new ObjetivoAprendizaje(unidadEditable(datos.unidadId()), datos.codigo().trim())));
    }

    @Transactional
    public ObjetivoVista actualizar(Long id, ObjetivoDatos datos) {
        ObjetivoAprendizaje o = buscar(id);
        unidadEditable(o.unidad.id);
        o.unidad = unidadEditable(datos.unidadId());
        o.codigo = datos.codigo().trim();
        return ver(repo.save(o));
    }

    @Transactional
    public void eliminar(Long id) {
        ObjetivoAprendizaje o = buscar(id);
        unidadEditable(o.unidad.id);
        repo.delete(o);
        repo.flush();
    }
}
