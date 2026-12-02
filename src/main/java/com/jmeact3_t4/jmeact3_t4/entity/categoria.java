package com.jmeact3_t4.jmeact3_t4.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * Una Categoria tiene MUCHOS Productos (@OneToMany).
 * El lado inverso de la relacion: mappedBy = "categoria"
 * (el campo categoria de Producto es el dueno, ahi vive la FK categoria_id).
 * NOTA: se mantiene el nombre de clase en minuscula (categoria) tal como
 * estaba en el proyecto original, para no romper los archivos que ya
 * lo importan. En un proyecto nuevo lo correcto seria Categoria.
 */
@Entity
@Table(name = "categorias")
public class categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la categoria es obligatorio")
    @Column(nullable = false, length = 100)
    private String nombre;

    // Una categoria -> muchos productos. @JsonIgnore evita el ciclo infinito
    // en el JSON (Categoria -> productos -> categoria -> ...).
    // El listado de productos de una categoria se consulta con
    // GET /api/productos, no dentro de la categoria.
    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Producto> productos = new ArrayList<>();

    // Constructores, Getters y Setters
    public categoria() {}

    public categoria(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }
}
