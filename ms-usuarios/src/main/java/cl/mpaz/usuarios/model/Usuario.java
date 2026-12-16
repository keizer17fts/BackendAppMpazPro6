package cl.mpaz.usuarios.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(columnNames = "nombre_usuario"))
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(name = "nombre_usuario", nullable = false, length = 70) public String nombreUsuario;
    @Column(name = "password_hash", nullable = false) public String passwordHash;
    @Column(nullable = false, length = 15) public String rol = "Estudiante";
    @Column(nullable = false) public boolean activo = true;
    public Usuario() {
    }

    public Usuario(String nombre, String hash, String rol) {
        this.nombreUsuario = nombre;
        this.passwordHash = hash;
        this.rol = rol;
    }
}
