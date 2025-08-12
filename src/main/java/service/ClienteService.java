package service;

import model.Cliente;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar las operaciones de clientes
 * Maneja el registro y búsqueda de clientes
 */
public class ClienteService {
    private Map<String, Cliente> clientes;
    private int contadorClientes;
    
    public ClienteService() {
        this.clientes = new HashMap<>();
        this.contadorClientes = 1;
        
        // Agregar cliente general por defecto
        Cliente clienteGeneral = new Cliente("C0000", "Cliente General", "", "General");
        clientes.put(clienteGeneral.getId(), clienteGeneral);
    }
    
    /**
     * Registra un nuevo cliente
     * @param cliente cliente a registrar
     * @return true si se registró correctamente
     */
    public boolean registrarCliente(Cliente cliente) {
        if (cliente == null || cliente.getId() == null || cliente.getId().trim().isEmpty()) {
            return false;
        }
        
        if (clientes.containsKey(cliente.getId())) {
            return false; // Ya existe un cliente con ese ID
        }
        
        clientes.put(cliente.getId(), cliente);
        return true;
    }
    
    /**
     * Crea un nuevo cliente con ID automático
     * @param nombre nombre del cliente
     * @param contacto contacto del cliente
     * @param tipoCliente tipo de cliente
     * @return cliente creado
     */
    public Cliente crearCliente(String nombre, String contacto, String tipoCliente) {
        String clienteId = generarIdCliente();
        Cliente cliente = new Cliente(clienteId, nombre, contacto, tipoCliente);
        clientes.put(clienteId, cliente);
        return cliente;
    }
    
    /**
     * Actualiza un cliente existente
     * @param cliente cliente actualizado
     * @return true si se actualizó correctamente
     */
    public boolean actualizarCliente(Cliente cliente) {
        if (cliente == null || !clientes.containsKey(cliente.getId())) {
            return false;
        }
        
        clientes.put(cliente.getId(), cliente);
        return true;
    }
    
    /**
     * Elimina un cliente
     * @param id ID del cliente a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean eliminarCliente(String id) {
        if (id == null || "C0000".equals(id)) { // No eliminar cliente general
            return false;
        }
        
        return clientes.remove(id) != null;
    }
    
    /**
     * Busca un cliente por ID
     * @param id ID del cliente
     * @return cliente encontrado o null
     */
    public Cliente buscarCliente(String id) {
        return clientes.get(id);
    }
    
    /**
     * Busca clientes por nombre
     * @param nombre nombre o parte del nombre
     * @return lista de clientes que coinciden
     */
    public List<Cliente> buscarClientesPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String nombreLower = nombre.toLowerCase();
        return clientes.values().stream()
                .filter(c -> c.getNombre().toLowerCase().contains(nombreLower))
                .collect(Collectors.toList());
    }
    
    /**
     * Busca clientes por tipo
     * @param tipo tipo de cliente
     * @return lista de clientes del tipo
     */
    public List<Cliente> buscarClientesPorTipo(String tipo) {
        if (tipo == null || tipo.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        return clientes.values().stream()
                .filter(c -> c.getTipoCliente().equalsIgnoreCase(tipo))
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene todos los clientes
     * @return lista de todos los clientes
     */
    public List<Cliente> obtenerTodosLosClientes() {
        return new ArrayList<>(clientes.values());
    }
    
    /**
     * Obtiene el cliente general
     * @return cliente general
     */
    public Cliente obtenerClienteGeneral() {
        return clientes.get("C0000");
    }
    
    /**
     * Obtiene clientes VIP
     * @param montoMinimo monto mínimo para ser VIP
     * @return lista de clientes VIP
     */
    public List<Cliente> obtenerClientesVIP(double montoMinimo) {
        return clientes.values().stream()
                .filter(c -> c.esClienteVIP(montoMinimo))
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene los mejores clientes por compras
     * @param limite cantidad de clientes a retornar
     * @return lista de mejores clientes
     */
    public List<Cliente> obtenerMejoresClientes(int limite) {
        return clientes.values().stream()
                .filter(c -> !"C0000".equals(c.getId())) // Excluir cliente general
                .sorted((c1, c2) -> Double.compare(c2.getTotalCompras(), c1.getTotalCompras()))
                .limit(limite)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene estadísticas de clientes
     * @return mapa con estadísticas
     */
    public Map<String, Object> obtenerEstadisticasClientes() {
        Map<String, Object> estadisticas = new HashMap<>();
        
        List<Cliente> clientesReales = clientes.values().stream()
                .filter(c -> !"C0000".equals(c.getId()))
                .collect(Collectors.toList());
        
        estadisticas.put("totalClientes", clientesReales.size());
        
        double totalCompras = clientesReales.stream()
                .mapToDouble(Cliente::getTotalCompras)
                .sum();
        estadisticas.put("totalComprasClientes", totalCompras);
        
        double promedioCompras = clientesReales.isEmpty() ? 0 :
                               clientesReales.stream()
                                       .mapToDouble(Cliente::getTotalCompras)
                                       .average()
                                       .orElse(0);
        estadisticas.put("promedioComprasPorCliente", promedioCompras);
        
        // Contar por tipo de cliente
        Map<String, Long> clientesPorTipo = clientesReales.stream()
                .collect(Collectors.groupingBy(Cliente::getTipoCliente, Collectors.counting()));
        estadisticas.put("clientesPorTipo", clientesPorTipo);
        
        return estadisticas;
    }
    
    /**
     * Obtiene todos los tipos de cliente disponibles
     * @return set de tipos de cliente
     */
    public Set<String> obtenerTiposCliente() {
        return clientes.values().stream()
                .map(Cliente::getTipoCliente)
                .collect(Collectors.toSet());
    }
    
    /**
     * Genera un ID único para un nuevo cliente
     * @return ID de cliente
     */
    private String generarIdCliente() {
        return String.format("C%04d", contadorClientes++);
    }
    
    /**
     * Verifica si existe un cliente con el ID dado
     * @param id ID a verificar
     * @return true si existe
     */
    public boolean existeCliente(String id) {
        return clientes.containsKey(id);
    }
    
    /**
     * Obtiene la cantidad de clientes registrados
     * @return cantidad de clientes
     */
    public int size() {
        return clientes.size() - 1; // Excluir cliente general
    }
    
    @Override
    public String toString() {
        return String.format("ClienteService{clientes=%d}", clientes.size() - 1);
    }
}

