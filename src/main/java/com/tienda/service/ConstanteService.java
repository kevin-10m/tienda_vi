package com.tienda.service;

import com.tienda.domain.Constante;
import com.tienda.repository.ConstanteRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConstanteService {

    private final ConstanteRepository constanteRepository;

    @Transactional(readOnly = true)
    public List<Constante> getConstantes() {
        return constanteRepository.findAllByOrderByAtributoAsc();
    }

    //Devuelve el valor de una constante o el valor por defecto si no existe
    @Transactional(readOnly = true)
    public String getValor(String atributo, String porDefecto) {
        return constanteRepository.findByAtributo(atributo)
                .map(Constante::getValor)
                .orElse(porDefecto);
    }

    @Transactional
    public void save(Constante constante) {
        constanteRepository.save(constante);
    }

    @Transactional
    public void delete(Integer idConstante) {
        if (!constanteRepository.existsById(idConstante)) {
            throw new IllegalArgumentException("La constante no existe: " + idConstante);
        }
        constanteRepository.deleteById(idConstante);
    }
}
