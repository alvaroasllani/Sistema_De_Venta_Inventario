package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Clase base Producto que puede ser extendida para diferentes tipos de negocio
 * Incluye atributos básicos que todo producto debe tener
 */
public class Producto {
    private String id;
    private String nombre;
    private double precio;
    private int cantidadEnStock;
    private String categoria;
    private String descripcion;
    private LocalDate fechaCreacion;
    
    // Constructor completo
    public Producto(String id, String nombre, double precio, int cantidadEnStock, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidadEnStock = cantidadEnStock;
        this.categoria = categoria;
        this.descripcion = "";
        this.fechaCreacion = LocalDate.now();
    }
    
    // Constructor con descripción
    public Producto(String id, String nombre, double precio, int cantidadEnStock, String categoria, String descripcion) {
        this(id, nombre, precio, cantidadEnStock, categoria);
        this.descripcion = descripcion;
    }
    
    // Constructor vacío para JavaFX
    public Producto() {
        this("", "", 0.0, 0, "");
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public double getPrecio() {
        return precio;
    }
    
    public void setPrecio(double precio) {
        if (precio >= 0) {
            this.precio = precio;
        }
    }
    
    public int getCantidadEnStock() {
        return cantidadEnStock;
    }
    
    public void setCantidadEnStock(int cantidadEnStock) {
        if (cantidadEnStock >= 0) {
            this.cantidadEnStock = cantidadEnStock;
        }
    }
    
    public String getCategoria() {
        return categoria;
    }
    
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    // Métodos de negocio
    
    /**
     * Reduce el stock del producto
     * @param cantidad cantidad a reducir
     * @return true si se pudo reducir, false si no hay suficiente stock
     */
    public boolean reducirStock(int cantidad) {
        if (cantidadEnStock >= cantidad) {
            cantidadEnStock -= cantidad;
            return true;
        }
        return false;
    }
    
    /**
     * Aumenta el stock del producto
     * @param cantidad cantidad a agregar
     */
    public void aumentarStock(int cantidad) {
        if (cantidad > 0) {
            cantidadEnStock += cantidad;
        }
    }
    
    /**
     * Verifica si hay suficiente stock
     * @param cantidad cantidad requerida
     * @return true si hay suficiente stock
     */
    public boolean hayStock(int cantidad) {
        return cantidadEnStock >= cantidad;
    }
    
    /**
     * Calcula el valor total del inventario para este producto
     * @return precio * cantidadEnStock
     */
    public double getValorInventario() {
        return precio * cantidadEnStock;
    }
    
    @Override
    public String toString() {
        return String.format("Producto{id='%s', nombre='%s', precio=%.2f, stock=%d, categoria='%s'}", 
                           id, nombre, precio, cantidadEnStock, categoria);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Producto producto = (Producto) obj;
        return Objects.equals(id, producto.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

