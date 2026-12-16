package cl.mpaz.actividades.service;

import cl.mpaz.actividades.dto.GestionDtos.*;
import cl.mpaz.actividades.model.Actividad;
import cl.mpaz.actividades.model.Pregunta;
import cl.mpaz.actividades.repository.ActividadRepository;
import cl.mpaz.actividades.repository.PreguntaRepository;
import cl.mpaz.actividades.repository.ResultadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class PreguntaService {
    private final PreguntaRepository repo;
    private final ActividadRepository actividades;
    private final ResultadoRepository resultados;
    public PreguntaService(PreguntaRepository repo, ActividadRepository actividades,
        ResultadoRepository resultados) {
        this.repo = repo;
        this.actividades = actividades;
        this.resultados = resultados;
    }

    private void sinEntregas(Pregunta p) {
        if (resultados.countByActividadId(p.actividad.id)> 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
            "No se puede modificar una pregunta con resultados entregados");
    }

    private PreguntaVista ver(Pregunta p) {
        return new PreguntaVista(p.id, p.actividad.id, p.enunciado, p.oa, p.orden);
    }

    private Pregunta buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Pregunta no encontrada"));
    }

    private Actividad actividad(Long id) {
        return actividades.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada"));
    }

    @Transactional(readOnly = true)
    public List<PreguntaVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public PreguntaVista obtener(Long id) {
        return ver(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<PreguntaVista> porActividad(Long id) {
        actividad(id);
        return repo.findByActividadIdOrderByOrdenAsc(id).stream().map(this::ver).toList();
    }

    @Transactional
    public PreguntaVista crear(PreguntaDatos datos) {
        return ver(repo.save(new Pregunta(actividad(datos.actividadId()), datos.enunciado().trim(),
                datos.oa(), datos.orden())));
    }

    @Transactional
    public PreguntaVista actualizar(Long id, PreguntaDatos datos) {
        Pregunta p = buscar(id);
        sinEntregas(p);
        p.actividad = actividad(datos.actividadId());
        if (resultados.countByActividadId(p.actividad.id)> 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La actividad ya tiene entregas");
        p.enunciado = datos.enunciado().trim();
        p.oa = datos.oa();
        p.orden = datos.orden();
        return ver(repo.save(p));
    }

    @Transactional
    public void eliminar(Long id) {
        Pregunta p = buscar(id);
        sinEntregas(p);
        repo.delete(p);
        repo.flush();
    }
}
