package model;

import java.time.LocalDate;

/**
 * Clase Negocio para manejar la configuración general del sistema
 * Contiene información básica del negocio y configuraciones
 */
public class Negocio {
    private String nombre;
    private String tipo;
    private String direccion;
    private String telefono;
    private String email;
    private String nit;
    private String propietario;
    private LocalDate fechaCreacion;
    private String moneda;
    private double montoVIP;
    
    public Negocio(String nombre, String tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.direccion = "";
        this.telefono = "";
        this.email = "";
        this.nit = "";
        this.propietario = "";
        this.fechaCreacion = LocalDate.now();
        this.moneda = "COP";
        this.montoVIP = 1000000.0; // Monto por defecto para ser cliente VIP
    }
    
    public Negocio(String nombre, String tipo, String direccion, String telefono, String propietario) {
        this(nombre, tipo);
        this.direccion = direccion;
        this.telefono = telefono;
        this.propietario = propietario;
    }
    
    // Constructor vacío
    public Negocio() {
        this("Mi Negocio", "General");
    }
    
    // Getters y Setters
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    public String getDireccion() {
        return direccion;
    }
    
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getNit() {
        return nit;
    }
    
    public void setNit(String nit) {
        this.nit = nit;
    }
    
    public String getPropietario() {
        return propietario;
    }
    
    public void setPropietario(String propietario) {
        this.propietario = propietario;
    }
    
    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public String getMoneda() {
        return moneda;
    }
    
    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }
    
    public double getMontoVIP() {
        return montoVIP;
    }
    
    public void setMontoVIP(double montoVIP) {
        this.montoVIP = montoVIP;
    }
    
    // Métodos de negocio
    
    /**
     * Obtiene información completa del negocio
     * @return cadena con información del negocio
     */
    public String getInformacionCompleta() {
        StringBuilder info = new StringBuilder();
        info.append("=== INFORMACIÓN DEL NEGOCIO ===\n");
        info.append("Nombre: ").append(nombre).append("\n");
        info.append("Tipo: ").append(tipo).append("\n");
        info.append("Propietario: ").append(propietario).append("\n");
        info.append("Dirección: ").append(direccion).append("\n");
        info.append("Teléfono: ").append(telefono).append("\n");
        info.append("Email: ").append(email).append("\n");
        info.append("NIT: ").append(nit).append("\n");
        info.append("Moneda: ").append(moneda).append("\n");
        info.append("Fecha de creación: ").append(fechaCreacion).append("\n");
        return info.toString();
    }
    
    @Override
    public String toString() {
        return String.format("Negocio{nombre='%s', tipo='%s', propietario='%s'}", 
                           nombre, tipo, propietario);
    }
}

