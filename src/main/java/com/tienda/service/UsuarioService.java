package com.tienda.service;

import com.tienda.domain.Usuario;
import com.tienda.repository.RolRepository;
import com.tienda.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    //Registra un usuario nuevo con la contraseña encriptada y el rol USER
    @Transactional
    public Usuario registrar(Usuario usuario) {
        if (usuarioRepository.existsByUsernameOrCorreo(usuario.getUsername(), usuario.getCorreo())) {
            throw new IllegalStateException("Usuario o correo ya registrado");
        }
        usuario.setIdUsuario(null);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setActivo(true);
        usuario.setRoles(new java.util.HashSet<>()); //Un usuario nuevo solo recibe el rol USER
        rolRepository.findByRol("USER").ifPresent(rol -> usuario.getRoles().add(rol));
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void agregarRol(Integer idUsuario, Integer idRol) {
        var usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe: " + idUsuario));
        var rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new IllegalArgumentException("Rol no existe: " + idRol));
        usuario.getRoles().add(rol);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void quitarRol(Integer idUsuario, Integer idRol) {
        var usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe: " + idUsuario));
        usuario.getRoles().removeIf(r -> r.getIdRol().equals(idRol));
        usuarioRepository.save(usuario);
    }

    //Activa o desactiva un usuario (un usuario inactivo no puede ingresar)
    @Transactional
    public void cambiarEstado(Integer idUsuario) {
        var usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe: " + idUsuario));
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
    }
}
