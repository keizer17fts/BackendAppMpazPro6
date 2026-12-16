package cl.mpaz.actividades.service;

import cl.mpaz.actividades.dto.GestionDtos.RespuestaVista;
import cl.mpaz.actividades.model.Respuesta;
import cl.mpaz.actividades.repository.RespuestaRepository;
import cl.mpaz.actividades.repository.ResultadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class RespuestaConsultaService {
    private final RespuestaRepository repo;
    private final ResultadoRepository resultados;
    public RespuestaConsultaService(RespuestaRepository repo, ResultadoRepository resultados) {
        this.repo = repo;
        this.resultados = resultados;
    }

    private RespuestaVista ver(Respuesta r) {
        return new RespuestaVista(r.id, r.resultado.id, r.pregunta.id,
            r.alternativaIndice, r.correcta);
    }

    @Transactional(readOnly = true)
    public List<RespuestaVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public RespuestaVista obtener(Long id) {
        return ver(repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Respuesta no encontrada")));
    }

    @Transactional(readOnly = true)
    public List<RespuestaVista> porResultado(Long id) {
        if (!resultados.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resultado no encontrado");
        return repo.findByResultadoId(id).stream().map(this::ver).toList();
    }
}
