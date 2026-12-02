package com.jmeact3_t4.jmeact3_t4.controller;

import com.jmeact3_t4.jmeact3_t4.entity.categoria;
import com.jmeact3_t4.jmeact3_t4.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Vistas Thymeleaf de Categoria (HTML, no JSON).
 *  GET  /categorias, GET /categorias/nuevo, POST /categorias/guardar,
 *  GET  /categorias/editar/{id}, POST /categorias/actualizar/{id},
 *  POST /categorias/eliminar/{id}
 */
@Controller
@RequestMapping("/categorias")
public class CategoriaWebController {

    private final CategoriaService categoriaService;

    public CategoriaWebController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listarCategorias());
        return "categorias/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("categoria", new categoria());
        model.addAttribute("titulo", "Nueva categoria");
        return "categorias/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("categoria") categoria categoria,
                          BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Nueva categoria");
            return "categorias/form";
        }
        categoriaService.guardarCategoria(categoria);
        return "redirect:/categorias";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("categoria", categoriaService.obtenerPorId(id));
        model.addAttribute("titulo", "Editar categoria");
        return "categorias/form";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("categoria") categoria categoria,
                             BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Editar categoria");
            return "categorias/form";
        }
        categoriaService.actualizarCategoria(id, categoria);
        return "redirect:/categorias";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        categoriaService.eliminarCategoria(id);
        return "redirect:/categorias";
    }
}
