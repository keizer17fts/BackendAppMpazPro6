package cl.mpaz.actividades.service;

import cl.mpaz.actividades.client.ContenidosClient;
import cl.mpaz.actividades.security.Acceso;
import cl.mpaz.actividades.dto.ActividadDtos.*;
import cl.mpaz.actividades.model.*;
import cl.mpaz.actividades.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class ActividadService {
    private final ActividadRepository actividades;
    private final PreguntaRepository preguntas;
    private final AlternativaRepository alternativas;
    private final ResultadoRepository resultados;
    private final RespuestaRepository respuestas;
    private final ContenidosClient contenidos;
    public ActividadService(ActividadRepository a, PreguntaRepository p, AlternativaRepository alt,
        ResultadoRepository r, RespuestaRepository resp, ContenidosClient c) {
        actividades = a;
        preguntas = p;
        alternativas = alt;
        resultados = r;
        respuestas = resp;
        contenidos = c;
    }

    public static String clavePractica(String unidad, int indice) {
        if (indice<0 || indice> 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tema inválido");
        return unidad + "__T" + indice;
    }

    private Actividad buscar(String clave) {
        return actividades.findByUnidadClave(clave).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada"));
    }

    @Transactional(readOnly = true)
    public ActividadVista pruebaFinal(String clave) {
        contenidos.comprobar(clave);
        Actividad a = buscar(clave);
        if (!"PRUEBA_FINAL".equals(a.tipo)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No es prueba final");
        return verActividad(a);
    }

    @Transactional(readOnly = true)
    public ActividadVista practica(String clave, int indice) {
        contenidos.comprobar(clave);
        return verActividad(buscar(clavePractica(clave, indice)));
    }

    private ActividadVista verActividad(Actividad a) {
        List<PreguntaVista> lista = preguntas.findByActividadIdOrderByOrdenAsc(a.id).stream().map(p -> {
                List<AlternativaVista> opciones = alternativas.findByPreguntaIdOrderByIndiceAsc(p.id).stream().map(x -> new AlternativaVista(x.indice, x.texto)).toList();
                Integer correcta = Acceso.estudiante()?null: alternativas.findByPreguntaIdOrderByIndiceAsc(p.id).stream().filter(x -> x.correcta).map(x -> x.indice).findFirst().orElse(null);
                return new PreguntaVista(p.id, p.enunciado, p.oa, opciones, correcta);
            }).toList();
        Integer limite = "PRUEBA_FINAL".equals(a.tipo)?a.maxIntentos: null;
        return new ActividadVista(a.id, a.unidadClave, a.titulo, a.instrucciones, a.tipo, a.temaIndice, limite, lista);
    }

    @Transactional(readOnly = true)
    public Map<String, Boolean> listaParaAutorizar(String clave, int totalTemas) {
        if (totalTemas<1 || totalTemas>100) return Map.of("lista", false);
        boolean lista = actividades.findByUnidadClave(clave).filter(a -> "PRUEBA_FINAL".equals(a.tipo)).map(this::completa).orElse(false);
        for (int i = 0; i<totalTemas && lista; i++) {
            lista = actividades.findByUnidadClave(clavePractica(clave, i)).filter(a -> "PRACTICA_TEMA".equals(a.tipo)).map(this::completa).orElse(false);
        }
        return Map.of("lista", lista);
    }

    private boolean completa(Actividad a) {
        List<Pregunta> lista = preguntas.findByActividadIdOrderByOrdenAsc(a.id);
        return!lista.isEmpty() && lista.stream().allMatch(p -> {
                var opciones = alternativas.findByPreguntaIdOrderByIndiceAsc(p.id);
                boolean cantidadValida = "PRACTICA_TEMA".equals(a.tipo)?opciones.size() == 4: opciones.size() >= 3 && opciones.size() <= 4;
                return p.oa != null && !p.oa.isBlank() && cantidadValida && opciones.stream().filter(x -> x.correcta).count() == 1;
            });
    }

    @Transactional(readOnly = true)
    public IntentosVista intentos(String clave, String usuario) {
        contenidos.comprobar(clave);
        if (Acceso.estudiante()) Acceso.propio(usuario);
        Actividad a = buscar(clave);
        if (!"PRUEBA_FINAL".equals(a.tipo)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo las pruebas finales tienen límites");
        long usados = resultados.countByUsuarioNombreIgnoreCaseAndActividadId(usuario, a.id);
        long restantes = Math.max(0,(long) a.maxIntentos - usados);
        return new IntentosVista(clave, usuario, a.maxIntentos, usados, restantes, restantes>0);
    }

    @Transactional
    public ActividadVista configurarIntentos(String clave, int maxIntentos) {
        if (maxIntentos<1 || maxIntentos>20) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El límite debe ser entre 1 y 20");
        Actividad a = actividades.bloquearPorClave(clave).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada"));
        if (!"PRUEBA_FINAL".equals(a.tipo)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La práctica es ilimitada");
        a.maxIntentos = maxIntentos;
        actividades.save(a);
        return verActividad(a);
    }

    @Transactional
    public ActividadVista asignarPractica(String clave, int indice, AsignarPractica datos) {
        var tema = contenidos.tema(clave, indice);
        contenidos.revision(clave);
        Actividad a = actividades.findByUnidadClave(clavePractica(clave, indice)).orElseGet(() -> {
                Actividad nueva = new Actividad(clavePractica(clave, indice), "Práctica: " + tema.titulo());
                nueva.tipo = "PRACTICA_TEMA"; nueva.unidadBase = clave; nueva.temaIndice = indice; nueva.maxIntentos = null;
                return actividades.save(nueva);
            });
        if (!"PRACTICA_TEMA".equals(a.tipo)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No es una práctica de tema");
        a.titulo = datos.titulo().trim();
        a.instrucciones = datos.instrucciones().trim();
        actividades.save(a);
        return verActividad(a);
    }

    // Una única transacción H2 para guardar los datos de la práctica y sus preguntas.
    // Si alguna pregunta es inválida, se revierte el guardado completo.
    @Transactional
    public ActividadVista guardarPracticaCompleta(String clave, int indice, GuardarPractica pedido) {
        ActividadVista actual = asignarPractica(
            clave,
            indice,
            new AsignarPractica(pedido.titulo(), pedido.instrucciones())
        );

        List<NuevaPregunta> nuevas = pedido.preguntas();
        if (actual.preguntas().size() + nuevas.size() > 20) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Una práctica puede tener como máximo 20 preguntas"
            );
        }

        for (NuevaPregunta pregunta : nuevas) {
            agregarPregunta(clave, indice, pregunta);
        }

        return verActividad(buscar(clavePractica(clave, indice)));
    }

    @Transactional
    public ActividadVista agregarPregunta(String clave, int indice, NuevaPregunta pedido) {
        Actividad a = actividades.bloquearPorClave(clavePractica(clave, indice)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Primero guarda la práctica"));
        if (!"PRACTICA_TEMA".equals(a.tipo))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las preguntas nuevas son solo de práctica");
        if (pedido.alternativas().size() != 4 || pedido.alternativas().stream().anyMatch(x -> x == null || x.isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se requieren cuatro alternativas completas");
        if (pedido.alternativas().stream().map(String::trim).distinct().count() != 4)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las alternativas deben ser diferentes");
        if (pedido.correcta()<0 || pedido.correcta()>3)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La respuesta correcta debe estar entre 0 y 3");
        var tema = contenidos.tema(clave, indice);
        if (!tema.oa().equals(pedido.oa().trim())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OA no coincide con el tema");
        contenidos.revision(clave);
        List<Pregunta> existentes = preguntas.findByActividadIdOrderByOrdenAsc(a.id);
        if (existentes.size() >= 20)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Máximo 20 preguntas por práctica");
        Pregunta nueva = preguntas.save(new Pregunta(a, pedido.enunciado().trim(), pedido.oa().trim(), existentes.size() + 1));
        for (int i = 0; i<4; i++) {
            alternativas.save(new Alternativa(nueva, pedido.alternativas().get(i).trim(), i, i == pedido.correcta()));
        }
        return verActividad(a);
    }

    @Transactional
    public ResultadoVista registrar(EnvioResultado env) {
        String nombre = env.usuarioNombre().trim().toLowerCase(Locale.ROOT);
        Acceso.propio(nombre);
        // Bloqueo por actividad: dos peticiones simultáneas no pueden gastar el mismo intento.
        Actividad a = actividades.bloquearPorClave(env.unidadClave()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada"));
        contenidos.comprobar(a.unidadBase == null?a.unidadClave.substring(0, a.unidadClave.contains("__T")?a.unidadClave.indexOf("__T"): a.unidadClave.length()): a.unidadBase);
        long usados = resultados.countByUsuarioNombreIgnoreCaseAndActividadId(nombre, a.id);
        if ("PRUEBA_FINAL".equals(a.tipo) && usados >= a.maxIntentos)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No quedan intentos para esta prueba final");
        List<Pregunta> lista = preguntas.findByActividadIdOrderByOrdenAsc(a.id);
        if (lista.isEmpty() || env.respuestas().size() != lista.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Responde todas las preguntas");
        int puntaje = 0;
        List<Respuesta> guardar = new ArrayList<>();
        Resultado resultado = new Resultado(a, nombre, 0, lista.size());
        for (Pregunta p: lista) {
            Integer indice = env.respuestas().get(p.id.toString());
            if (indice == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la pregunta " + p.id);
            Alternativa opcion = alternativas.findByPreguntaIdOrderByIndiceAsc(p.id).stream().filter(alt -> alt.indice == indice).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Alternativa inválida"));
            if (opcion.correcta) puntaje++;
            guardar.add(new Respuesta(resultado, p, indice, opcion.correcta));
        }
        resultado.puntaje = puntaje;
        resultado = resultados.save(resultado);
        respuestas.saveAll(guardar);
        return verResultado(resultado);
    }

    @Transactional
    public ResultadoVista validar(Long id) {
        Resultado r = resultados.bloquear(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resultado inexistente"));
        if (Boolean.TRUE.equals(r.validado)) throw new ResponseStatusException(HttpStatus.CONFLICT, "El resultado ya fue validado");
        r.validado = true;
        r.docenteValidador = Acceso.usuario().nombreUsuario();
        r.fechaValidacion = java.time.Instant.now();
        return verResultado(resultados.save(r));
    }

    @Transactional(readOnly = true)
    public List<ResultadoVista> todos() {
        return resultados.findAllByOrderByFechaDesc().stream().map(this::verResultado).toList();
    }

    @Transactional(readOnly = true)
    public List<ResultadoVista> deUsuario(String nombre) {
        return resultados.findByUsuarioNombreIgnoreCaseOrderByFechaDesc(nombre).stream().map(this::verResultado).toList();
    }

    private List<RevisionRespuesta> revision(Resultado r) {
        return respuestas.findByResultadoId(r.id).stream().sorted(Comparator.comparing(x -> x.pregunta.orden)).map(resp -> {
                Pregunta p = resp.pregunta;
                var opciones = alternativas.findByPreguntaIdOrderByIndiceAsc(p.id);
                String elegida = opciones.stream().filter(o -> o.indice == resp.alternativaIndice).map(o -> o.texto).findFirst().orElse("No disponible");
                String correcta = opciones.stream().filter(o -> o.correcta).map(o -> o.texto).findFirst().orElse("No disponible");
                return new RevisionRespuesta(p.enunciado, p.oa, elegida, correcta, resp.correcta);
            }).toList();
    }

    @Transactional(readOnly = true)
    public InformeVista informe(Long id) {
        Resultado r = resultados.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resultado inexistente"));
        ResultadoVista resultado = verResultado(r);
        Map<String, int[]> porOA = new LinkedHashMap<>();
        for (var resp: resultado.revision()) {
            int[] cuenta = porOA.computeIfAbsent(resp.oa() == null?"Sin OA": resp.oa(), k -> new int[2]);
            cuenta[resp.correcta()?0: 1]++;
        }
        var rendimiento = porOA.entrySet().stream().map(e -> new RendimientoOA(e.getKey(), e.getValue()[0], e.getValue()[1])).toList();
        String clave = r.actividad.unidadBase == null?r.actividad.unidadClave.split("__T")[0]: r.actividad.unidadBase;
        var unidad = contenidos.unidad(clave);
        return new InformeVista(
            resultado,
            unidad == null?clave: unidad.nombre(),
            r.docenteValidador,
            r.fechaValidacion == null?null: r.fechaValidacion.toString(),
            rendimiento
        );
    }

    private ResultadoVista verResultado(Resultado r) {
        return new ResultadoVista(r.id, r.usuarioNombre, r.actividad.unidadClave, r.actividad.tipo,
            r.actividad.temaIndice, r.puntaje, r.total,
            (int) resultados.countByUsuarioNombreIgnoreCaseAndActividadIdAndIdLessThanEqual(r.usuarioNombre, r.actividad.id, r.id),
            Boolean.TRUE.equals(r.validado), r.fecha.toString(), revision(r));
    }
}
