package service;

import model.Venta;
import model.Cliente;
import model.Producto;
import model.ItemVenta;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar las operaciones de venta
 * Maneja el historial de ventas y las operaciones relacionadas
 */
public class VentaService {
    private Map<String, Venta> ventas;
    private Inventario inventario;
    private int contadorVentas;
    
    public VentaService(Inventario inventario) {
        this.ventas = new HashMap<>();
        this.inventario = inventario;
        this.contadorVentas = 1;
    }
    
    /**
     * Procesa una nueva venta
     * @param cliente cliente que realiza la compra
     * @param itemsVenta lista de items a vender
     * @param metodoPago método de pago
     * @return venta procesada o null si hay error
     */
    public Venta procesarVenta(Cliente cliente, List<ItemVenta> itemsVenta, String metodoPago) {
        if (itemsVenta == null || itemsVenta.isEmpty()) {
            return null;
        }
        
        // Validar stock disponible para todos los items
        for (ItemVenta item : itemsVenta) {
            if (!inventario.validarStock(item.getProducto().getId(), item.getCantidad())) {
                throw new RuntimeException("Stock insuficiente para el producto: " + 
                                         item.getProducto().getNombre());
            }
        }
        
        // Crear la venta
        String ventaId = generarIdVenta();
        Venta venta = new Venta(ventaId, cliente);
        venta.setMetodoPago(metodoPago);
        
        // Agregar items a la venta y reducir stock
        for (ItemVenta item : itemsVenta) {
            venta.agregarItem(item.getProducto(), item.getCantidad(), item.getPrecioUnitario());
            inventario.reducirStock(item.getProducto().getId(), item.getCantidad());
        }
        
        // Actualizar total de compras del cliente
        if (cliente != null) {
            cliente.agregarCompra(venta.getTotal());
        }
        
        // Guardar la venta
        ventas.put(ventaId, venta);
        
        return venta;
    }
    
    /**
     * Crea una nueva venta vacía
     * @param cliente cliente asociado
     * @return nueva venta
     */
    public Venta crearVenta(Cliente cliente) {
        String ventaId = generarIdVenta();
        Venta venta = new Venta(ventaId, cliente);
        return venta;
    }
    
    /**
     * Agrega un item a una venta existente
     * @param venta venta a modificar
     * @param producto producto a agregar
     * @param cantidad cantidad del producto
     * @return true si se agregó correctamente
     */
    public boolean agregarItemVenta(Venta venta, Producto producto, int cantidad) {
        if (venta == null || producto == null || cantidad <= 0) {
            return false;
        }
        
        if (!inventario.validarStock(producto.getId(), cantidad)) {
            return false;
        }
        
        venta.agregarItem(producto, cantidad);
        return true;
    }
    
    /**
     * Finaliza una venta y la guarda en el historial
     * @param venta venta a finalizar
     * @return true si se finalizó correctamente
     */
    public boolean finalizarVenta(Venta venta) {
        if (venta == null || !venta.tieneItems()) {
            return false;
        }
        
        // Reducir stock de todos los items
        for (ItemVenta item : venta.getItems()) {
            if (!inventario.reducirStock(item.getProducto().getId(), item.getCantidad())) {
                // Si no se puede reducir el stock, revertir cambios anteriores
                revertirStock(venta);
                return false;
            }
        }
        
        // Actualizar cliente
        if (venta.getCliente() != null) {
            venta.getCliente().agregarCompra(venta.getTotal());
        }
        
        // Guardar venta
        ventas.put(venta.getId(), venta);
        return true;
    }
    
    /**
     * Cancela una venta y revierte el stock
     * @param ventaId ID de la venta a cancelar
     * @return true si se canceló correctamente
     */
    public boolean cancelarVenta(String ventaId) {
        Venta venta = ventas.get(ventaId);
        if (venta == null) {
            return false;
        }
        
        // Revertir stock
        revertirStock(venta);
        
        // Marcar como cancelada
        venta.setEstado("Cancelada");
        
        return true;
    }
    
    /**
     * Obtiene una venta por ID
     * @param id ID de la venta
     * @return venta encontrada o null
     */
    public Venta obtenerVenta(String id) {
        return ventas.get(id);
    }
    
    /**
     * Obtiene todas las ventas
     * @return lista de todas las ventas
     */
    public List<Venta> obtenerTodasLasVentas() {
        return new ArrayList<>(ventas.values());
    }
    
    /**
     * Obtiene ventas por fecha
     * @param fecha fecha de las ventas
     * @return lista de ventas de la fecha
     */
    public List<Venta> obtenerVentasPorFecha(LocalDate fecha) {
        return ventas.values().stream()
                .filter(v -> v.getFecha().toLocalDate().equals(fecha))
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene ventas entre fechas
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return lista de ventas en el rango
     */
    public List<Venta> obtenerVentasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        return ventas.values().stream()
                .filter(v -> {
                    LocalDate fechaVenta = v.getFecha().toLocalDate();
                    return !fechaVenta.isBefore(fechaInicio) && !fechaVenta.isAfter(fechaFin);
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene ventas de un cliente específico
     * @param cliente cliente
     * @return lista de ventas del cliente
     */
    public List<Venta> obtenerVentasPorCliente(Cliente cliente) {
        if (cliente == null) {
            return new ArrayList<>();
        }
        
        return ventas.values().stream()
                .filter(v -> v.getCliente() != null && v.getCliente().equals(cliente))
                .collect(Collectors.toList());
    }
    
    /**
     * Calcula el total de ventas en un período
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return total de ventas
     */
    public double calcularTotalVentas(LocalDate fechaInicio, LocalDate fechaFin) {
        return obtenerVentasEntreFechas(fechaInicio, fechaFin).stream()
                .filter(v -> !"Cancelada".equals(v.getEstado()))
                .mapToDouble(Venta::getTotal)
                .sum();
    }
    
    /**
     * Obtiene estadísticas de ventas
     * @return mapa con estadísticas
     */
    public Map<String, Object> obtenerEstadisticasVentas() {
        Map<String, Object> estadisticas = new HashMap<>();
        
        List<Venta> ventasActivas = ventas.values().stream()
                .filter(v -> !"Cancelada".equals(v.getEstado()))
                .collect(Collectors.toList());
        
        estadisticas.put("totalVentas", ventasActivas.size());
        estadisticas.put("totalIngresos", ventasActivas.stream().mapToDouble(Venta::getTotal).sum());
        
        // Ventas de hoy
        LocalDate hoy = LocalDate.now();
        List<Venta> ventasHoy = obtenerVentasPorFecha(hoy);
        estadisticas.put("ventasHoy", ventasHoy.size());
        estadisticas.put("ingresosHoy", ventasHoy.stream().mapToDouble(Venta::getTotal).sum());
        
        // Promedio de venta
        double promedioVenta = ventasActivas.isEmpty() ? 0 : 
                              ventasActivas.stream().mapToDouble(Venta::getTotal).average().orElse(0);
        estadisticas.put("promedioVenta", promedioVenta);
        
        return estadisticas;
    }
    
    /**
     * Obtiene los productos más vendidos
     * @param limite cantidad de productos a retornar
     * @return lista de productos más vendidos
     */
    public List<Map<String, Object>> obtenerProductosMasVendidos(int limite) {
        Map<String, Integer> ventasPorProducto = new HashMap<>();
        
        ventas.values().stream()
                .filter(v -> !"Cancelada".equals(v.getEstado()))
                .forEach(venta -> {
                    venta.getItems().forEach(item -> {
                        String productoId = item.getProducto().getId();
                        ventasPorProducto.merge(productoId, item.getCantidad(), Integer::sum);
                    });
                });
        
        return ventasPorProducto.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limite)
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    Producto producto = inventario.buscarProducto(entry.getKey());
                    item.put("producto", producto);
                    item.put("cantidadVendida", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Genera un ID único para una nueva venta
     * @return ID de venta
     */
    private String generarIdVenta() {
        return String.format("V%04d", contadorVentas++);
    }
    
    /**
     * Revierte el stock de una venta
     * @param venta venta cuyo stock se va a revertir
     */
    private void revertirStock(Venta venta) {
        for (ItemVenta item : venta.getItems()) {
            inventario.aumentarStock(item.getProducto().getId(), item.getCantidad());
        }
    }
    
    @Override
    public String toString() {
        return String.format("VentaService{ventas=%d, totalIngresos=%.2f}", 
                           ventas.size(), ventas.values().stream().mapToDouble(Venta::getTotal).sum());
    }
}
