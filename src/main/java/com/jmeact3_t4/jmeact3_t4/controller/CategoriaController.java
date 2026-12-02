package com.jmeact3_t4.jmeact3_t4.controller;

import com.jmeact3_t4.jmeact3_t4.entity.categoria;
import com.jmeact3_t4.jmeact3_t4.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de Categoria. Sin este controlador no habia forma de crear
 * categorias desde la API: habia que insertarlas a mano en MySQL para
 * poder crear un producto. Ahora el flujo es:
 *   1. POST /api/categorias  {"nombre":"Electronica"}
 *   2. POST /api/productos   {"nombre":"Laptop","precio":12999,"categoria":{"id":1}}
 *
 *  GET    /api/categorias
 *  GET    /api/categorias/{id}
 *  POST   /api/categorias       -> 201
 *  PUT    /api/categorias/{id}
 *  DELETE /api/categorias/{id}  -> 204 (borra tambien sus productos, ver CategoriaService)
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<categoria> obtenerTodas() {
        return categoriaService.listarCategorias();
    }

    @GetMapping("/{id}")
    public categoria obtenerPorId(@PathVariable Long id) {
        return categoriaService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<categoria> crearCategoria(@Valid @RequestBody categoria categoria) {
        categoria creada = categoriaService.guardarCategoria(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public categoria actualizarCategoria(@PathVariable Long id,
                                         @Valid @RequestBody categoria detalles) {
        return categoriaService.actualizarCategoria(id, detalles);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        categoriaService.eliminarCategoria(id);
        return ResponseEntity.noContent().build();
    }
}
