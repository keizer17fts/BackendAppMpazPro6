package cl.mpaz.actividades.service;

import cl.mpaz.actividades.dto.GestionDtos.*;
import cl.mpaz.actividades.model.Alternativa;
import cl.mpaz.actividades.model.Pregunta;
import cl.mpaz.actividades.repository.AlternativaRepository;
import cl.mpaz.actividades.repository.PreguntaRepository;
import cl.mpaz.actividades.repository.ResultadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class AlternativaService {
    private final AlternativaRepository repo;
    private final PreguntaRepository preguntas;
    private final ResultadoRepository resultados;
    public AlternativaService(AlternativaRepository repo, PreguntaRepository preguntas,
        ResultadoRepository resultados) {
        this.repo = repo;
        this.preguntas = preguntas;
        this.resultados = resultados;
    }

    private void sinEntregas(Pregunta p) {
        if (resultados.countByActividadId(p.actividad.id)> 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
            "No se pueden modificar alternativas con entregas registradas");
    }

    private AlternativaVista ver(Alternativa a) {
        return new AlternativaVista(a.id, a.pregunta.id, a.texto, a.indice, a.correcta);
    }

    private Alternativa buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Alternativa no encontrada"));
    }

    private Pregunta pregunta(Long id) {
        return preguntas.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Pregunta no encontrada"));
    }

    private void indiceValido(int indice) {
        if (indice<0 || indice> 3)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indice de alternativa entre 0 y 3");
    }

    @Transactional(readOnly = true)
    public List<AlternativaVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public AlternativaVista obtener(Long id) {
        return ver(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<AlternativaVista> porPregunta(Long id) {
        pregunta(id);
        return repo.findByPreguntaIdOrderByIndiceAsc(id).stream().map(this::ver).toList();
    }

    @Transactional
    public AlternativaVista crear(AlternativaDatos datos) {
        indiceValido(datos.indice());
        Pregunta p = pregunta(datos.preguntaId());
        sinEntregas(p);
        return ver(repo.save(new Alternativa(p, datos.texto().trim(),
                datos.indice(), datos.correcta())));
    }

    @Transactional
    public AlternativaVista actualizar(Long id, AlternativaDatos datos) {
        indiceValido(datos.indice());
        Alternativa a = buscar(id);
        sinEntregas(a.pregunta);
        a.pregunta = pregunta(datos.preguntaId());
        sinEntregas(a.pregunta);
        a.texto = datos.texto().trim();
        a.indice = datos.indice();
        a.correcta = datos.correcta();
        return ver(repo.save(a));
    }

    @Transactional
    public void eliminar(Long id) {
        Alternativa a = buscar(id);
        sinEntregas(a.pregunta);
        repo.delete(a);
        repo.flush();
    }
}
