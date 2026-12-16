package cl.mpaz.usuarios.service;

import cl.mpaz.usuarios.dto.*;
import cl.mpaz.usuarios.model.Usuario;
import cl.mpaz.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    private UsuarioVista vista(Usuario u) {
        return new UsuarioVista(u.id, u.nombreUsuario, u.rol, u.activo);
    }

    @Transactional(readOnly = true)
    public List<UsuarioVista> listar() {
        return repository.findAll().stream().map(this::vista).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioVista obtener(Long id) {
        return vista(repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado")));
    }

    @Transactional(readOnly = true)
    public UsuarioVista porNombre(String nombre) {
        return vista(repository.findByNombreUsuarioIgnoreCase(nombre).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado")));
    }

    @Transactional(readOnly = true)
    public boolean existe(String nombre) {
        return repository.existsByNombreUsuarioIgnoreCase(nombre);
    }

    @Transactional
    public UsuarioVista registrar(Credenciales datos) {
        String nombre = datos.nombreUsuario().trim().toLowerCase(Locale.ROOT);
        if (!nombre.matches("[a-z0-9._-]{3,70}") || datos.contrasena().length()<6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario inválido o contraseña demasiado corta");
        if (repository.existsByNombreUsuarioIgnoreCase(nombre))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        // Registro público crea únicamente estudiantes.
        return vista(repository.save(new Usuario(nombre, encoder.encode(datos.contrasena()), "Estudiante")));
    }

    @Transactional
    public UsuarioVista cambiarActivo(Long id, boolean activo) {
        Usuario u = repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        u.activo = activo;
        return vista(repository.save(u));
    }

    @Transactional(readOnly = true)
    public UsuarioVista login(Credenciales datos) {
        Usuario u = repository.findByNombreUsuarioIgnoreCase(datos.nombreUsuario().trim()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
        if (!u.activo || !encoder.matches(datos.contrasena(), u.passwordHash))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        return vista(u);
    }
}
