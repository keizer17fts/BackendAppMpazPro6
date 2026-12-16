package cl.mpaz.usuarios;

import cl.mpaz.usuarios.model.*;
import cl.mpaz.usuarios.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.*;

@Configuration
public class UsuariosIniciales {
    @Bean CommandLineRunner cargarUsuarios(UsuarioRepository repo) {
        return args -> {
            BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
            String[][] demo = {
                {
                    "estudiante", "alumno123", "Estudiante"
                },
                {
                    "docente", "profe123", "Docente"
                },
                {
                    "utp", "utp123", "UTP"
                },
                {
                    "lucas", "lucas123", "Estudiante"
                },
                {
                    "sofia", "sofia123", "Estudiante"
                },
                {
                    "camila.docente", "camila123", "Docente"
                },
                {
                    "patricia.utp", "patricia123", "UTP"
                }
            };
            for (String[] item: demo) if (!repo.existsByNombreUsuarioIgnoreCase(item[0]))
                repo.save(new Usuario(item[0], enc.encode(item[1]), item[2]));
        };
    }
}
