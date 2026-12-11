package com.tienda.repository;

import com.tienda.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    //Busca un usuario activo por su username (para el login)
    public Optional<Usuario> findByUsernameAndActivoTrue(String username);

    public Optional<Usuario> findByUsername(String username);

    //Valida si ya existe un usuario con ese username o correo
    public boolean existsByUsernameOrCorreo(String username, String correo);
}
