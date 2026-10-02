package com.tienda.service;

import com.tienda.domain.Categoria;
import com.tienda.repository.CategoriaRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j

@Service
@RequiredArgsConstructor
public class CategoriaService {

    //Se enlaza con el repositorio por medio de un CategoriaRepository
    private final CategoriaRepository categoriaRepository;
    private final FirebaseStorageService FirebaseStorageService;

    @Transactional(readOnly = true)
    public List<Categoria> getCategorias(boolean activo) {
        if (activo) {    //Si solo quiero las categorias activas
            return categoriaRepository.findByActivoTrue();
        } else {   //Quiero todas las categorias 
            return categoriaRepository.findAll();
        }
    }

    @Transactional(readOnly = true)
    public Optional<Categoria> getCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }

    //Si el Categoria tiene un valor... se hace un update... si no tiene valor un insert
    public void save(Categoria categoria, MultipartFile imagenFile) {
        categoria = categoriaRepository.save(categoria);
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = FirebaseStorageService.uploadImage(
                        imagenFile,
                        "categoria",
                        categoria.getIdCategoria());
                categoria.setRutaImagen(rutaImagen);
                categoriaRepository.save(categoria);
            } catch (Exception e) {
                log.warn("No fue posible subir la imagen categoria: " + categoria.getIdCategoria(), e);
            }
        }
    }

//Se valida si la categoria existe y luego se intenta eliminar
    public void delete(Integer idCategoria) {
        if (!categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoria no existe: " + idCategoria);
        }
        try {
            categoriaRepository.deleteById(idCategoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se elimina la categoria, tiene dados asociados: " + idCategoria, e);
        }
    }
}
