package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Clase Cliente para almacenar información básica de clientes
 */
public class Cliente {
    private String id;
    private String nombre;
    private String contacto;
    private String tipoCliente;
    private String email;
    private String direccion;
    private LocalDate fechaRegistro;
    private double totalCompras;
    
    // Constructor completo
    public Cliente(String id, String nombre, String contacto, String tipoCliente) {
        this.id = id;
        this.nombre = nombre;
        this.contacto = contacto;
        this.tipoCliente = tipoCliente;
        this.email = "";
        this.direccion = "";
        this.fechaRegistro = LocalDate.now();
        this.totalCompras = 0.0;
    }
    
    // Constructor con información adicional
    public Cliente(String id, String nombre, String contacto, String tipoCliente, String email, String direccion) {
        this(id, nombre, contacto, tipoCliente);
        this.email = email;
        this.direccion = direccion;
    }
    
    // Constructor vacío para JavaFX
    public Cliente() {
        this("", "", "", "Regular");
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
    
    public String getContacto() {
        return contacto;
    }
    
    public void setContacto(String contacto) {
        this.contacto = contacto;
    }
    
    public String getTipoCliente() {
        return tipoCliente;
    }
    
    public void setTipoCliente(String tipoCliente) {
        this.tipoCliente = tipoCliente;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getDireccion() {
        return direccion;
    }
    
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public double getTotalCompras() {
        return totalCompras;
    }
    
    public void setTotalCompras(double totalCompras) {
        this.totalCompras = totalCompras;
    }
    
    // Métodos de negocio
    
    /**
     * Agrega el monto de una compra al total de compras del cliente
     * @param monto monto de la compra
     */
    public void agregarCompra(double monto) {
        if (monto > 0) {
            this.totalCompras += monto;
        }
    }
    
    /**
     * Determina si el cliente es VIP basado en sus compras totales
     * @param montoMinimo monto mínimo para ser VIP
     * @return true si es cliente VIP
     */
    public boolean esClienteVIP(double montoMinimo) {
        return totalCompras >= montoMinimo;
    }
    
    @Override
    public String toString() {
        return String.format("Cliente{id='%s', nombre='%s', tipo='%s', totalCompras=%.2f}", 
                           id, nombre, tipoCliente, totalCompras);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cliente cliente = (Cliente) obj;
        return Objects.equals(id, cliente.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

