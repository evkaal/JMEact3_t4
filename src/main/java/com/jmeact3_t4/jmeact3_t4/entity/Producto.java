package com.jmeact3_t4.jmeact3_t4.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Entidad principal del CRUD.
 * Un Producto pertenece a UNA Categoria (@ManyToOne).
 * La llave foranea es categoria_id en la tabla productos.
 */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @PositiveOrZero(message = "El precio no puede ser negativo")
    @Column(nullable = false)
    private Double precio;

    // Muchos productos -> una categoria. EAGER para que en las vistas
    // y en el JSON siempre se vea el nombre de la categoria, no solo su id.
    // @JsonIgnoreProperties("productos") rompe el ciclo infinito
    // Producto -> Categoria -> productos -> Producto ... al serializar a JSON.
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    @JsonIgnoreProperties("productos")
    @NotNull(message = "La categoria es obligatoria")
    private categoria categoria;

    // Constructores, Getters y Setters
    public Producto() {}

    public Producto(String nombre, Double precio, categoria categoria) {
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
    public categoria getCategoria() { return categoria; }
    public void setCategoria(categoria categoria) { this.categoria = categoria; }
}
