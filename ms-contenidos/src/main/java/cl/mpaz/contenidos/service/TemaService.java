package cl.mpaz.contenidos.service;

import cl.mpaz.contenidos.dto.GestionDtos.*;
import cl.mpaz.contenidos.model.ObjetivoAprendizaje;
import cl.mpaz.contenidos.model.Tema;
import cl.mpaz.contenidos.model.Unidad;
import cl.mpaz.contenidos.repository.ObjetivoRepository;
import cl.mpaz.contenidos.repository.TemaRepository;
import cl.mpaz.contenidos.repository.UnidadRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class TemaService {
    private final TemaRepository repo;
    private final UnidadRepository unidades;
    private final ObjetivoRepository objetivos;
    public TemaService(TemaRepository repo, UnidadRepository unidades, ObjetivoRepository objetivos) {
        this.repo = repo;
        this.unidades = unidades;
        this.objetivos = objetivos;
    }

    private TemaVista ver(Tema t) {
        return new TemaVista(t.id, t.unidad.id, t.objetivo.id, t.titulo,
            t.explicacion, t.ejemplo, t.desafio, t.orden);
    }

    private Tema buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Tema no encontrado"));
    }

    private Unidad unidadEditable(Long id) {
        Unidad u = unidades.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada"));
        if ("Autorizado".equalsIgnoreCase(u.estado))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La unidad está autorizada");
        return u;
    }

    private ObjetivoAprendizaje objetivo(Long id, Long unidadId) {
        ObjetivoAprendizaje o = objetivos.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "OA no encontrado"));
        if (!o.unidad.id.equals(unidadId))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El OA debe pertenecer a la misma unidad");
        return o;
    }

    @Transactional(readOnly = true)
    public List<TemaVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public TemaVista obtener(Long id) {
        return ver(buscar(id));
    }

    @Transactional
    public TemaVista crear(TemaDatos datos) {
        Unidad u = unidadEditable(datos.unidadId());
        Tema t = new Tema(u, objetivo(datos.objetivoId(), u.id), datos.titulo().trim(),
            datos.explicacion().trim(), datos.ejemplo(), datos.desafio(), datos.orden());
        return ver(repo.save(t));
    }

    @Transactional
    public TemaVista actualizar(Long id, TemaDatos datos) {
        Tema t = buscar(id);
        unidadEditable(t.unidad.id);
        Unidad u = unidadEditable(datos.unidadId());
        t.unidad = u;
        t.objetivo = objetivo(datos.objetivoId(), u.id);
        t.titulo = datos.titulo().trim();
        t.explicacion = datos.explicacion().trim();
        t.ejemplo = datos.ejemplo();
        t.desafio = datos.desafio();
        t.orden = datos.orden();
        return ver(repo.save(t));
    }

    @Transactional
    public void eliminar(Long id) {
        Tema t = buscar(id);
        unidadEditable(t.unidad.id);
        repo.delete(t);
        repo.flush();
    }
}
