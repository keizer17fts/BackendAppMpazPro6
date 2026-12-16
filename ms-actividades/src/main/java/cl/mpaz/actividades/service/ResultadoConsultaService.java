package cl.mpaz.actividades.service;

import cl.mpaz.actividades.dto.GestionDtos.ResultadoVista;
import cl.mpaz.actividades.model.Resultado;
import cl.mpaz.actividades.repository.ResultadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ResultadoConsultaService {
    private final ResultadoRepository repo;
    public ResultadoConsultaService(ResultadoRepository repo) {
        this.repo = repo;
    }

    private ResultadoVista ver(Resultado r) {
        return new ResultadoVista(r.id, r.actividad.id, r.usuarioNombre, r.puntaje,
            r.total, r.fecha.toString(), Boolean.TRUE.equals(r.validado));
    }

    @Transactional(readOnly = true)
    public List<ResultadoVista> listar() {
        return repo.findAllByOrderByFechaDesc().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public ResultadoVista obtener(Long id) {
        return ver(repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Resultado no encontrado")));
    }

    @Transactional(readOnly = true)
    public List<ResultadoVista> porUsuario(String usuario) {
        return repo.findByUsuarioNombreIgnoreCaseOrderByFechaDesc(usuario).stream().map(this::ver).toList();
    }
}
