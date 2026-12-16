package cl.mpaz.usuarios.service;

import cl.mpaz.usuarios.dto.UsuarioVista;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SesionServiceTest {
    @Test void tokenValidoYRevocacion() {
        UsuarioService usuarios = mock(UsuarioService.class);
        var u = new UsuarioVista(1L, "lucas", "Estudiante", true);
        when (usuarios.obtener(1L)).thenReturn(u);
        SesionService sesiones = new SesionService(usuarios);
        var login = sesiones.abrir(u);
        assertNotNull(login.token());
        assertEquals("Estudiante", sesiones.verificar("Bearer " + login.token()).rol());
        sesiones.cerrar("Bearer " + login.token());
        assertThrows(ResponseStatusException.class,() -> sesiones.verificar("Bearer " + login.token()));
    }
    @Test void noAceptaUsuarioInactivo() {
        UsuarioService usuarios = mock(UsuarioService.class);
        var u = new UsuarioVista(1L, "lucas", "Estudiante", true);
        when (usuarios.obtener(1L)).thenReturn(new UsuarioVista(1L, "lucas", "Estudiante", false));
        SesionService sesiones = new SesionService(usuarios);
        var token = sesiones.abrir(u).token();
        assertThrows(ResponseStatusException.class,() -> sesiones.verificar("Bearer " + token));
    }
}
