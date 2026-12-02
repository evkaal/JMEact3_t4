package com.jmeact3_t4.jmeact3_t4.service;

import com.jmeact3_t4.jmeact3_t4.entity.categoria;
import com.jmeact3_t4.jmeact3_t4.repository.catRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** Logica de negocio de Categoria (CRUD completo). */
@Service
@Transactional
public class CategoriaService {

    private final catRepo categoriaRepository;

    public CategoriaService(catRepo categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public categoria obtenerPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Categoria no encontrada con id " + id));
    }

    public categoria guardarCategoria(categoria categoria) {
        validar(categoria);
        return categoriaRepository.save(categoria);
    }

    public categoria actualizarCategoria(Long id, categoria detalles) {
        validar(detalles);
        categoria categoria = obtenerPorId(id); // 404 si no existe
        categoria.setNombre(detalles.getNombre());
        return categoriaRepository.save(categoria);
    }

    public void eliminarCategoria(Long id) {
        categoria categoria = obtenerPorId(id);
        // OJO: por el cascade = ALL en Categoria.productos, al borrar una
        // categoria se borran tambien sus productos. Si eso no se quiere,
        // primero hay que mover o borrar esos productos a mano.
        categoriaRepository.delete(categoria);
    }

    private void validar(categoria categoria) {
        if (categoria == null || categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoria es obligatorio");
        }
    }
}
