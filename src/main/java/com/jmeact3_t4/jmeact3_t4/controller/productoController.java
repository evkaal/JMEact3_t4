package com.jmeact3_t4.jmeact3_t4.controller;

import com.jmeact3_t4.jmeact3_t4.entity.Producto;
import com.jmeact3_t4.jmeact3_t4.service.proService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de Producto. JSON, para Postman / Bruno.
 * Las vistas HTML viven en ProductoWebController (/productos).
 *
 *  GET    /api/productos       -> listar todos (con categoria.nombre)
 *  GET    /api/productos/{id}  -> uno por id
 *  POST   /api/productos       -> crear (201). Body: {"nombre":"...","precio":...,"categoria":{"id":1}}
 *  PUT    /api/productos/{id}  -> actualizar
 *  DELETE /api/productos/{id}  -> eliminar (204)
 */
@RestController
@RequestMapping("/api/productos")
public class productoController {

    private final proService productoService;

    public productoController(proService productoService) {
        this.productoService = productoService;
    }

    // LEER todos
    @GetMapping
    public List<Producto> obtenerTodos() {
        return productoService.listarProductos();
    }

    // LEER uno por id (FALTABA en la version original)
    @GetMapping("/{id}")
    public Producto obtenerPorId(@PathVariable Long id) {
        return productoService.obtenerPorId(id);
    }

    // CREAR
    @PostMapping
    public ResponseEntity<Producto> crearProducto(@Valid @RequestBody Producto producto) {
        Producto creado = productoService.guardarProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // ACTUALIZAR
    @PutMapping("/{id}")
    public Producto actualizarProducto(@PathVariable Long id,
                                       @Valid @RequestBody Producto detallesProducto) {
        return productoService.actualizarProducto(id, detallesProducto);
    }

    // ELIMINAR
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }
}
