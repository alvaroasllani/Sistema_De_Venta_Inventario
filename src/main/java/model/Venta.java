package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clase Venta para registrar transacciones de venta
 * Contiene lista de productos vendidos, cliente, total y fecha
 */
public class Venta {
    private String id;
    private Cliente cliente;
    private List<ItemVenta> items;
    private double total;
    private LocalDateTime fecha;
    private String metodoPago;
    private String estado;
    private String observaciones;
    
    public Venta(String id, Cliente cliente) {
        this.id = id;
        this.cliente = cliente;
        this.items = new ArrayList<>();
        this.total = 0.0;
        this.fecha = LocalDateTime.now();
        this.metodoPago = "Efectivo";
        this.estado = "Completada";
        this.observaciones = "";
    }
    
    public Venta(String id) {
        this(id, null);
    }
    
    // Constructor vacío para JavaFX
    public Venta() {
        this("", null);
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public Cliente getCliente() {
        return cliente;
    }
    
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
    
    public List<ItemVenta> getItems() {
        return new ArrayList<>(items);
    }
    
    public void setItems(List<ItemVenta> items) {
        this.items = new ArrayList<>(items);
        calcularTotal();
    }
    
    public double getTotal() {
        return total;
    }
    
    public LocalDateTime getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
    
    public String getMetodoPago() {
        return metodoPago;
    }
    
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    // Métodos de negocio
    
    /**
     * Agrega un item a la venta
     * @param producto producto a agregar
     * @param cantidad cantidad del producto
     */
    public void agregarItem(Producto producto, int cantidad) {
        if (producto != null && cantidad > 0) {
            ItemVenta item = new ItemVenta(producto, cantidad);
            items.add(item);
            calcularTotal();
        }
    }
    
    /**
     * Agrega un item a la venta con precio personalizado
     * @param producto producto a agregar
     * @param cantidad cantidad del producto
     * @param precioUnitario precio unitario personalizado
     */
    public void agregarItem(Producto producto, int cantidad, double precioUnitario) {
        if (producto != null && cantidad > 0 && precioUnitario >= 0) {
            ItemVenta item = new ItemVenta(producto, cantidad, precioUnitario);
            items.add(item);
            calcularTotal();
        }
    }
    
    /**
     * Elimina un item de la venta
     * @param index índice del item a eliminar
     */
    public void eliminarItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            calcularTotal();
        }
    }
    
    /**
     * Calcula el total de la venta
     */
    private void calcularTotal() {
        total = items.stream()
                    .mapToDouble(ItemVenta::getSubtotal)
                    .sum();
    }
    
    /**
     * Obtiene la cantidad total de items en la venta
     * @return cantidad total de items
     */
    public int getCantidadTotalItems() {
        return items.stream()
                   .mapToInt(ItemVenta::getCantidad)
                   .sum();
    }
    
    /**
     * Verifica si la venta tiene items
     * @return true si tiene items
     */
    public boolean tieneItems() {
        return !items.isEmpty();
    }
    
    /**
     * Aplica un descuento porcentual a la venta
     * @param porcentaje porcentaje de descuento (0-100)
     */
    public void aplicarDescuento(double porcentaje) {
        if (porcentaje >= 0 && porcentaje <= 100) {
            double descuento = total * (porcentaje / 100.0);
            total -= descuento;
        }
    }
    
    @Override
    public String toString() {
        String clienteNombre = (cliente != null) ? cliente.getNombre() : "Cliente General";
        return String.format("Venta{id='%s', cliente='%s', items=%d, total=%.2f, fecha=%s}", 
                           id, clienteNombre, items.size(), total, fecha.toLocalDate());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Venta venta = (Venta) obj;
        return Objects.equals(id, venta.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

