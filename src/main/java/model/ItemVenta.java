package model;

/**
 * Clase que representa un item dentro de una venta
 * Contiene el producto, cantidad vendida y subtotal
 */
public class ItemVenta {
    private Producto producto;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;
    
    public ItemVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
        this.subtotal = precioUnitario * cantidad;
    }
    
    public ItemVenta(Producto producto, int cantidad, double precioUnitario) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = precioUnitario * cantidad;
    }
    
    // Getters y Setters
    public Producto getProducto() {
        return producto;
    }
    
    public void setProducto(Producto producto) {
        this.producto = producto;
        recalcularSubtotal();
    }
    
    public int getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        recalcularSubtotal();
    }
    
    public double getPrecioUnitario() {
        return precioUnitario;
    }
    
    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
        recalcularSubtotal();
    }
    
    public double getSubtotal() {
        return subtotal;
    }
    
    // Métodos de negocio
    private void recalcularSubtotal() {
        this.subtotal = precioUnitario * cantidad;
    }
    
    @Override
    public String toString() {
        return String.format("ItemVenta{producto='%s', cantidad=%d, precio=%.2f, subtotal=%.2f}", 
                           producto.getNombre(), cantidad, precioUnitario, subtotal);
    }
}

