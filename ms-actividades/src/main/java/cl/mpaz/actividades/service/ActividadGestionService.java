package cl.mpaz.actividades.service;

import cl.mpaz.actividades.dto.GestionDtos.*;
import cl.mpaz.actividades.model.Actividad;
import cl.mpaz.actividades.repository.ActividadRepository;
import cl.mpaz.actividades.repository.ResultadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ActividadGestionService {
    private final ActividadRepository repo;
    private final ResultadoRepository resultados;
    public ActividadGestionService(ActividadRepository repo, ResultadoRepository resultados) {
        this.repo = repo;
        this.resultados = resultados;
    }

    private ActividadVista ver(Actividad a) {
        return new ActividadVista(a.id, a.unidadClave, a.unidadBase, a.titulo,
            a.tipo, a.temaIndice, "PRUEBA_FINAL".equals(a.tipo)?a.maxIntentos: null,
            a.instrucciones);
    }

    private Actividad buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada"));
    }

    @Transactional(readOnly = true)
    public List<ActividadVista> listar() {
        return repo.findAll().stream().map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public ActividadVista obtener(Long id) {
        return ver(buscar(id));
    }

    @Transactional
    public ActividadVista crear(ActividadDatos datos) {
        String unidad = datos.unidadBase().trim();
        String tipo = datos.tipo().trim().toUpperCase();
        String clave;
        if ("PRUEBA_FINAL".equals(tipo)) {
            if (datos.temaIndice() != null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La prueba final no lleva indice de tema");
            if (datos.maxIntentos() == null || datos.maxIntentos()<1 || datos.maxIntentos()> 20)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Intentos entre 1 y 20");
            clave = unidad;
        } else if ("PRACTICA_TEMA".equals(tipo)) {
            if (datos.temaIndice() == null || datos.temaIndice()<0 || datos.temaIndice()> 100)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indice de tema incorrecto");
            clave = ActividadService.clavePractica(unidad, datos.temaIndice());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de actividad no permitido");
        }
        if (repo.findByUnidadClave(clave).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La actividad de esa unidad o tema ya existe");
        Actividad a = new Actividad(clave, datos.titulo().trim());
        a.unidadBase = unidad;
        a.tipo = tipo;
        a.temaIndice = datos.temaIndice();
        a.maxIntentos = "PRUEBA_FINAL".equals(tipo)?datos.maxIntentos(): null;
        a.instrucciones = datos.instrucciones();
        return ver(repo.save(a));
    }

    @Transactional
    public ActividadVista actualizar(Long id, ActividadEdicion datos) {
        Actividad a = buscar(id);
        a.titulo = datos.titulo().trim();
        a.instrucciones = datos.instrucciones().trim();
        // No se permiten cambios de tipo ni de intentos desde este CRUD.
        return ver(repo.save(a));
    }

    @Transactional
    public void eliminar(Long id) {
        Actividad a = buscar(id);
        if (resultados.countByActividadId(id)> 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Actividad con resultados");
        repo.delete(a);
        repo.flush();
    }
}
