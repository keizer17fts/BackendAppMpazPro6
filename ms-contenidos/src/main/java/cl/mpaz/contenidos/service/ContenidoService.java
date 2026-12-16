package cl.mpaz.contenidos.service;

import cl.mpaz.contenidos.dto.ContenidoDtos.*;
import cl.mpaz.contenidos.model.*;
import cl.mpaz.contenidos.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import cl.mpaz.contenidos.security.Acceso;

@Service
public class ContenidoService {
    private final AsignaturaRepository asignaturas;
    private final UnidadRepository unidades;
    private final ObjetivoRepository objetivos;
    private final TemaRepository temas;
    private final cl.mpaz.contenidos.client.ActividadesClient actividades;
    public ContenidoService(
        AsignaturaRepository a,
        UnidadRepository u,
        ObjetivoRepository o,
        TemaRepository t,
        cl.mpaz.contenidos.client.ActividadesClient actividades
    ) {
        asignaturas = a;
        unidades = u;
        objetivos = o;
        temas = t;
        this.actividades = actividades;
    }

    private UnidadVista ver(Unidad u) {
        return new UnidadVista(u.id, u.clave, u.nombre, u.estado, u.orden, temas.findByUnidadClaveOrderByOrdenAsc(u.clave).size());
    }

    @Transactional(readOnly = true)
    public List<AsignaturaVista> asignaturas() {
        return asignaturas.findAll().stream().map(a -> new AsignaturaVista(a.id, a.nombre, a.descripcion)).toList();
    }

    @Transactional(readOnly = true)
    public List<UnidadVista> unidades(String nombre) {
        asignaturas.findByNombreIgnoreCase(nombre).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignatura no encontrada"));
        return unidades.findByAsignaturaNombreIgnoreCaseOrderByOrdenAsc(nombre).stream().filter(u -> !Acceso.estudiante() ||
            "Autorizado".equals(u.estado)).map(this::ver).toList();
    }

    @Transactional(readOnly = true)
    public UnidadVista unidad(String clave) {
        return ver(accesible(clave));
    }

    private Unidad buscar(String clave) {
        return unidades.findByClave(clave).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada"));
    }

    private Unidad accesible(String clave) {
        Unidad u = buscar(clave);
        if (Acceso.estudiante() && !"Autorizado".equals(u.estado)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unidad pendiente de autorización UTP");
        return u;
    }

    @Transactional
    public TemaVista crearTema(String clave, NuevoTema datos) {
        Unidad u = unidades.bloquearPorClave(clave).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada"));
        ObjetivoAprendizaje oa = objetivos.findById(datos.objetivoId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OA inexistente"));
        if (!oa.unidad.id.equals(u.id)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El OA no pertenece a la unidad");
        var existentes = temas.findByUnidadClaveOrderByOrdenAsc(clave);
        if (existentes.size() >= 100) throw new ResponseStatusException(HttpStatus.CONFLICT, "Máximo 100 temas por unidad");
        int orden = existentes.stream().mapToInt(t -> t.orden).max().orElse(0) + 1;
        Tema t = temas.save(new Tema(u, oa, datos.titulo().trim(), datos.explicacion().trim(), datos.ejemplo(), datos.desafio(), orden));
        u.estado = "En revisión";
        unidades.save(u);
        return new TemaVista(t.id, t.titulo, oa.codigo, t.explicacion, t.ejemplo, t.desafio, t.orden);
    }

    @Transactional
    public UnidadVista solicitarRevision(String clave) {
        Unidad u = unidades.bloquearPorClave(clave).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada"));
        u.estado = "En revisión";
        return ver(unidades.save(u));
    }

    @Transactional(readOnly = true)
    public List<ObjetivoVista> oas(String clave) {
        accesible(clave);
        return objetivos.findByUnidadClaveOrderByIdAsc(clave).stream().map(o -> new ObjetivoVista(o.id, o.codigo)).toList();
    }

    @Transactional(readOnly = true)
    public List<TemaVista> temas(String clave) {
        accesible(clave);
        return temas.findByUnidadClaveOrderByOrdenAsc(clave).stream().map(t -> new TemaVista(t.id, t.titulo, t.objetivo.codigo, t.explicacion, t.ejemplo, t.desafio, t.orden)).toList();
    }

    @Transactional
    public UnidadVista cambiarEstadoUnidad(String clave, EstadoRequest peticion) {
        String estado = peticion.estado().trim();
        if (!List.of("Autorizado", "Observado").contains(estado))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido");
        Unidad u = unidades.bloquearPorClave(clave).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidad no encontrada"));
        if ("Autorizado".equals(u.estado))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Una unidad autorizada solo se puede consultar");
        if ("Autorizado".equals(estado)) actividades.comprobar(clave, temas.findByUnidadClaveOrderByOrdenAsc(clave).size());
        u.estado = estado;
        return ver(unidades.save(u));
    }
}
