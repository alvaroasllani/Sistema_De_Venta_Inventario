package service;

import model.Producto;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Clase Inventario para manejar la gestión de productos
 * Proporciona funcionalidades CRUD para productos
 */
public class Inventario {
    private Map<String, Producto> productos;
    private Set<String> categorias;
    
    public Inventario() {
        this.productos = new HashMap<>();
        this.categorias = new HashSet<>();
    }
    
    // Métodos CRUD para productos
    
    /**
     * Agrega un nuevo producto al inventario
     * @param producto producto a agregar
     * @return true si se agregó correctamente, false si ya existe
     */
    public boolean agregarProducto(Producto producto) {
        if (producto == null || producto.getId() == null || producto.getId().trim().isEmpty()) {
            return false;
        }
        
        if (productos.containsKey(producto.getId())) {
            return false; // Ya existe un producto con ese ID
        }
        
        productos.put(producto.getId(), producto);
        categorias.add(producto.getCategoria());
        return true;
    }
    
    /**
     * Actualiza un producto existente
     * @param producto producto actualizado
     * @return true si se actualizó correctamente
     */
    public boolean actualizarProducto(Producto producto) {
        if (producto == null || !productos.containsKey(producto.getId())) {
            return false;
        }
        
        productos.put(producto.getId(), producto);
        categorias.add(producto.getCategoria());
        return true;
    }
    
    /**
     * Elimina un producto del inventario
     * @param id ID del producto a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean eliminarProducto(String id) {
        if (id == null || !productos.containsKey(id)) {
            return false;
        }
        
        productos.remove(id);
        actualizarCategorias();
        return true;
    }
    
    /**
     * Busca un producto por ID
     * @param id ID del producto
     * @return producto encontrado o null
     */
    public Producto buscarProducto(String id) {
        return productos.get(id);
    }
    
    /**
     * Busca productos por nombre (búsqueda parcial)
     * @param nombre nombre o parte del nombre
     * @return lista de productos que coinciden
     */
    public List<Producto> buscarProductosPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String nombreLower = nombre.toLowerCase();
        return productos.values().stream()
                .filter(p -> p.getNombre().toLowerCase().contains(nombreLower))
                .collect(Collectors.toList());
    }
    
    /**
     * Busca productos por categoría
     * @param categoria categoría del producto
     * @return lista de productos de la categoría
     */
    public List<Producto> buscarProductosPorCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        return productos.values().stream()
                .filter(p -> p.getCategoria().equalsIgnoreCase(categoria))
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene todos los productos del inventario
     * @return lista de todos los productos
     */
    public List<Producto> obtenerTodosLosProductos() {
        return new ArrayList<>(productos.values());
    }
    
    /**
     * Obtiene productos con stock bajo
     * @param stockMinimo stock mínimo considerado como bajo
     * @return lista de productos con stock bajo
     */
    public List<Producto> obtenerProductosStockBajo(int stockMinimo) {
        return productos.values().stream()
                .filter(p -> p.getCantidadEnStock() <= stockMinimo)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene todas las categorías disponibles
     * @return set de categorías
     */
    public Set<String> obtenerCategorias() {
        return new HashSet<>(categorias);
    }
    
    /**
     * Valida si hay suficiente stock para una venta
     * @param id ID del producto
     * @param cantidad cantidad requerida
     * @return true si hay suficiente stock
     */
    public boolean validarStock(String id, int cantidad) {
        Producto producto = productos.get(id);
        return producto != null && producto.hayStock(cantidad);
    }
    
    /**
     * Reduce el stock de un producto
     * @param id ID del producto
     * @param cantidad cantidad a reducir
     * @return true si se redujo correctamente
     */
    public boolean reducirStock(String id, int cantidad) {
        Producto producto = productos.get(id);
        if (producto != null) {
            return producto.reducirStock(cantidad);
        }
        return false;
    }
    
    /**
     * Aumenta el stock de un producto
     * @param id ID del producto
     * @param cantidad cantidad a aumentar
     * @return true si se aumentó correctamente
     */
    public boolean aumentarStock(String id, int cantidad) {
        Producto producto = productos.get(id);
        if (producto != null) {
            producto.aumentarStock(cantidad);
            return true;
        }
        return false;
    }
    
    /**
     * Calcula el valor total del inventario
     * @return valor total del inventario
     */
    public double calcularValorTotalInventario() {
        return productos.values().stream()
                .mapToDouble(Producto::getValorInventario)
                .sum();
    }
    
    /**
     * Obtiene estadísticas del inventario
     * @return mapa con estadísticas
     */
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();
        
        estadisticas.put("totalProductos", productos.size());
        estadisticas.put("totalCategorias", categorias.size());
        estadisticas.put("valorTotalInventario", calcularValorTotalInventario());
        
        int totalItems = productos.values().stream()
                .mapToInt(Producto::getCantidadEnStock)
                .sum();
        estadisticas.put("totalItems", totalItems);
        
        long productosStockBajo = productos.values().stream()
                .filter(p -> p.getCantidadEnStock() <= 5)
                .count();
        estadisticas.put("productosStockBajo", productosStockBajo);
        
        return estadisticas;
    }
    
    /**
     * Actualiza la lista de categorías basada en los productos actuales
     */
    private void actualizarCategorias() {
        categorias.clear();
        productos.values().forEach(p -> categorias.add(p.getCategoria()));
    }
    
    /**
     * Verifica si el inventario está vacío
     * @return true si está vacío
     */
    public boolean estaVacio() {
        return productos.isEmpty();
    }
    
    /**
     * Obtiene la cantidad de productos en el inventario
     * @return cantidad de productos
     */
    public int size() {
        return productos.size();
    }
    
    @Override
    public String toString() {
        return String.format("Inventario{productos=%d, categorias=%d, valorTotal=%.2f}", 
                           productos.size(), categorias.size(), calcularValorTotalInventario());
    }
}

