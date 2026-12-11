package com.tienda.service;

import com.tienda.domain.Ruta;
import com.tienda.repository.RolRepository;
import com.tienda.repository.RutaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RutaService {

    private final RutaRepository rutaRepository;
    private final RolRepository rolRepository;

    @Transactional(readOnly = true)
    public List<Ruta> getRutas() {
        return rutaRepository.findAllByOrderByRutaAsc();
    }

    //Si idRol es nulo la ruta queda abierta (no requiere rol)
    @Transactional
    public void save(Ruta ruta, Integer idRol) {
        if (idRol == null) {
            ruta.setRol(null);
            ruta.setRequiereRol(false);
        } else {
            var rol = rolRepository.findById(idRol)
                    .orElseThrow(() -> new IllegalArgumentException("Rol no existe: " + idRol));
            ruta.setRol(rol);
            ruta.setRequiereRol(true);
        }
        ruta.setRuta(ruta.getRuta().trim());
        rutaRepository.save(ruta);
    }

    @Transactional
    public void delete(Integer idRuta) {
        if (!rutaRepository.existsById(idRuta)) {
            throw new IllegalArgumentException("La ruta no existe: " + idRuta);
        }
        rutaRepository.deleteById(idRuta);
    }
}
