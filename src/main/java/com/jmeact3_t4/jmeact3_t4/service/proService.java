package com.jmeact3_t4.jmeact3_t4.service;

import com.jmeact3_t4.jmeact3_t4.entity.Producto;
import com.jmeact3_t4.jmeact3_t4.entity.categoria;
import com.jmeact3_t4.jmeact3_t4.repository.catRepo;
import com.jmeact3_t4.jmeact3_t4.repository.proRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Logica de negocio de Producto. El controlador solo recibe la peticion
 * y devuelve la respuesta; todo lo demas (validar, resolver la categoria
 * por su id, decidir si existe) vive aqui.
 */
@Service
@Transactional
public class proService {

    private final proRepository productoRepository;
    private final catRepo categoriaRepository;

    // Inyeccion por constructor (recomendada sobre @Autowired en el campo)
    public proService(proRepository productoRepository, catRepo categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Producto no encontrado con id " + id));
    }

    public Producto guardarProducto(Producto producto) {
        validar(producto);
        // La categoria que llega del JSON / formulario solo trae el id.
        // Hay que buscar la entidad real en la BD; si no, Hibernate
        // intentaria guardar una categoria "fantasma" y fallaria.
        producto.setCategoria(resolverCategoria(producto.getCategoria()));
        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(Long id, Producto detalles) {
        validar(detalles);
        Producto producto = obtenerPorId(id); // 404 si no existe
        producto.setNombre(detalles.getNombre());
        producto.setPrecio(detalles.getPrecio());
        producto.setCategoria(resolverCategoria(detalles.getCategoria()));
        return productoRepository.save(producto);
    }

    public void eliminarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new NoSuchElementException("Producto no encontrado con id " + id);
        }
        productoRepository.deleteById(id);
    }

    // ---- helpers privados ----

    private categoria resolverCategoria(categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            throw new IllegalArgumentException("El producto necesita una categoria (categoria.id)");
        }
        return categoriaRepository.findById(categoria.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Categoria no encontrada con id " + categoria.getId()));
    }

    private void validar(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (producto.getPrecio() == null || producto.getPrecio() < 0) {
            throw new IllegalArgumentException("El precio es obligatorio y no puede ser negativo");
        }
    }
}
