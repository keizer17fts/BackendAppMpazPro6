package cl.mpaz.actividades.service;

import cl.mpaz.actividades.client.ContenidosClient;
import cl.mpaz.actividades.model.Actividad;
import cl.mpaz.actividades.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActividadServiceTest {
    @Test void clavePracticaMantieneIndice() {
        assertEquals("Historia__T0", ActividadService.clavePractica("Historia", 0));
        assertThrows(ResponseStatusException.class,() -> ActividadService.clavePractica("Historia", - 1));
    }
    @Test void noSeConfiguranIntentosDePracticaNiValoresInvalidos() {
        var actividades = mock(ActividadRepository.class);
        var servicio = new ActividadService(
            actividades,
            mock(PreguntaRepository.class),
            mock(AlternativaRepository.class),
            mock(ResultadoRepository.class),
            mock(RespuestaRepository.class),
            mock(ContenidosClient.class)
        );
        var practica = new Actividad("Historia__T0", "Práctica");
        practica.tipo = "PRACTICA_TEMA";
        when (actividades.bloquearPorClave("Historia__T0")).thenReturn(Optional.of(practica));
        assertThrows(ResponseStatusException.class,() -> servicio.configurarIntentos("Historia__T0", 2));
        assertThrows(ResponseStatusException.class,() -> servicio.configurarIntentos("Historia", 0));
    }
}
