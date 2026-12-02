package com.jmeact3_t4.jmeact3_t4.controller;

import com.jmeact3_t4.jmeact3_t4.entity.Producto;
import com.jmeact3_t4.jmeact3_t4.service.CategoriaService;
import com.jmeact3_t4.jmeact3_t4.service.proService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Vistas Thymeleaf de Producto (HTML, no JSON).
 *  GET  /productos            -> lista
 *  GET  /productos/nuevo      -> formulario vacio
 *  POST /productos/guardar    -> crear
 *  GET  /productos/editar/{id} -> formulario con datos
 *  POST /productos/actualizar/{id} -> actualizar
 *  POST /productos/eliminar/{id}   -> eliminar (el HTML no tiene DELETE,
 *                                      por eso el formulario usa POST)
 * La lista muestra producto.categoria.nombre, no solo el id.
 */
@Controller
@RequestMapping("/productos")
public class ProductoWebController {

    private final proService productoService;
    private final CategoriaService categoriaService;

    public ProductoWebController(proService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("productos", productoService.listarProductos());
        return "productos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Producto producto = new Producto();
        // Categoria vacia para que el <select th:field="*{categoria.id}"> del
        // formulario pueda enlazarse aunque el producto aun no tenga una.
        producto.setCategoria(new com.jmeact3_t4.jmeact3_t4.entity.categoria());
        model.addAttribute("producto", producto);
        model.addAttribute("categorias", categoriaService.listarCategorias());
        model.addAttribute("titulo", "Nuevo producto");
        return "productos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("producto") Producto producto,
                          BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarCategorias());
            model.addAttribute("titulo", "Nuevo producto");
            return "productos/form";
        }
        try {
            productoService.guardarProducto(producto);
        } catch (RuntimeException ex) {
            model.addAttribute("categorias", categoriaService.listarCategorias());
            model.addAttribute("titulo", "Nuevo producto");
            model.addAttribute("error", ex.getMessage());
            return "productos/form";
        }
        return "redirect:/productos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("producto", productoService.obtenerPorId(id));
        model.addAttribute("categorias", categoriaService.listarCategorias());
        model.addAttribute("titulo", "Editar producto");
        return "productos/form";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("producto") Producto producto,
                             BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarCategorias());
            model.addAttribute("titulo", "Editar producto");
            return "productos/form";
        }
        try {
            productoService.actualizarProducto(id, producto);
        } catch (RuntimeException ex) {
            model.addAttribute("categorias", categoriaService.listarCategorias());
            model.addAttribute("titulo", "Editar producto");
            model.addAttribute("error", ex.getMessage());
            return "productos/form";
        }
        return "redirect:/productos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return "redirect:/productos";
    }
}
