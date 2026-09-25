package com.tienda.service;

import com.tienda.domain.Categoria;
import com.tienda.repository.CategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service 
@RequiredArgsConstructor 
public class CategoriaService {
    
    //Se enlaza con el repositorio por medio de un CategoriaRepository
    private final CategoriaRepository categoriaRepository;
    
    @Transactional(readOnly=true)
    public List<Categoria> getCategorias(boolean activo) {
        if (activo) {    //Si solo quiero las categorias activas
            return categoriaRepository.findByActivoTrue();
        } else {   //Quiero todas las categorias 
            return categoriaRepository.findAll();
        }
    }
}