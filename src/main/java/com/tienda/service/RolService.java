package com.tienda.service;

import com.tienda.domain.Rol;
import com.tienda.repository.RolRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RolService {

    private final RolRepository rolRepository;

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    @Transactional
    public void save(Rol rol) {
        rol.setRol(rol.getRol().trim().toUpperCase());
        rolRepository.save(rol);
    }

    @Transactional
    public void delete(Integer idRol) {
        if (!rolRepository.existsById(idRol)) {
            throw new IllegalArgumentException("El rol no existe: " + idRol);
        }
        try {
            rolRepository.deleteById(idRol);
            rolRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("El rol tiene datos asociados: " + idRol, e);
        }
    }
}
