# Sistema de Ventas e Inventario

## Descripción

Sistema de ventas con gestión de inventario desarrollado en JavaFX con programación orientada a objetos. Diseñado como una plantilla genérica que puede adaptarse a distintos tipos de negocios (restaurantes, gimnasios, ferreterías, tiendas, etc.).

## Características Principales

### 🏪 Gestión de Negocio

- Configuración personalizable del negocio
- Soporte para diferentes tipos de negocio
- Información de contacto y configuración de moneda

### 📦 Gestión de Inventario

- Agregar, editar y eliminar productos
- Búsqueda y filtrado por nombre y categoría
- Control de stock automático
- Alertas de stock bajo
- Valoración del inventario

### 💰 Sistema de Ventas

- Interfaz intuitiva para registrar ventas
- Selección de productos con verificación de stock
- Cálculo automático de totales
- Soporte para diferentes métodos de pago
- Reducción automática de inventario

### 👥 Gestión de Clientes

- Registro de clientes con información completa
- Clasificación por tipos (Regular, VIP, Mayorista, etc.)
- Historial de compras por cliente
- Sistema de clientes VIP por monto de compras

### 📊 Reportes y Estadísticas

- Historial completo de ventas
- Filtrado por fechas y clientes
- Estadísticas de ventas diarias y mensuales
- Productos más vendidos
- Exportación de reportes

## Arquitectura del Sistema

### Estructura de Paquetes

```
src/main/java/
├── model/           # Clases del modelo de datos
│   ├── Producto.java
│   ├── Cliente.java
│   ├── Venta.java
│   ├── ItemVenta.java
│   └── Negocio.java
├── service/         # Servicios de negocio
│   ├── Inventario.java
│   ├── VentaService.java
│   └── ClienteService.java
└── app/            # Interfaz gráfica y aplicación
    ├── SistemaVentasApp.java
    ├── InventarioWindow.java
    ├── VentaWindow.java
    ├── HistorialVentasWindow.java
    ├── ClienteWindow.java
    └── [otras ventanas...]
```

### Clases Principales

#### Modelo de Datos

- **Producto**: Representa un producto con ID, nombre, precio, stock y categoría
- **Cliente**: Información de clientes con historial de compras
- **Venta**: Transacción de venta con items, cliente y totales
- **ItemVenta**: Línea de venta con producto, cantidad y subtotal
- **Negocio**: Configuración general del negocio

#### Servicios

- **Inventario**: Gestión CRUD de productos y control de stock
- **VentaService**: Procesamiento de ventas y historial
- **ClienteService**: Gestión de clientes y clasificaciones

## Requisitos del Sistema

### Software Necesario

- **Java 17** o superior
- **Maven 3.8** o superior
- **JavaFX 17** (incluido en las dependencias)

### Especificaciones Mínimas

- **RAM**: 512 MB
- **Espacio en disco**: 100 MB
- **Sistema Operativo**: Windows 10/11, macOS 10.15+, Linux Ubuntu 18.04+

## Instalación y Ejecución

### 1. Clonar o Descargar el Proyecto

```bash
# Si tienes el proyecto en Git
git clone [URL_DEL_REPOSITORIO]
cd sistema-ventas-inventario

# O simplemente descomprime el archivo ZIP
```

### 2. Compilar el Proyecto

```bash
# Compilar con Maven
mvn clean compile

# O compilar y empaquetar
mvn clean package
```

### 3. Ejecutar la Aplicación

#### Opción A: Con Maven

```bash
mvn javafx:run
```

#### Opción B: Con Java (después de compilar)

```bash
java -cp "target/classes;target/dependency/*" app.SistemaVentasApp
```

#### Opción C: JAR Ejecutable

```bash
# Crear JAR ejecutable
mvn clean package

# Ejecutar el JAR
java -jar target/sistema-ventas-inventario-1.0.0.jar
```

## Guía de Uso

### Primer Uso

1. **Configuración Inicial**: Ve a "Configuración" para establecer los datos de tu negocio
2. **Agregar Productos**: Usa "Gestión de Inventario" para agregar tus productos
3. **Registrar Clientes**: Opcionalmente, registra clientes frecuentes
4. **Comenzar Ventas**: Usa "Registrar Venta" para procesar transacciones

### Funcionalidades Principales

#### Gestión de Inventario

- **Agregar Producto**: Completa ID, nombre, precio, stock y categoría
- **Editar Producto**: Selecciona un producto y haz clic en "Editar"
- **Eliminar Producto**: Selecciona y confirma la eliminación
- **Buscar**: Usa los filtros por nombre o categoría

#### Registrar Ventas

1. Selecciona el cliente (o usa "Cliente General")
2. Busca y agrega productos a la venta
3. Ajusta cantidades si es necesario
4. Selecciona el método de pago
5. Procesa la venta

#### Historial de Ventas

- **Ver Todas**: Lista completa de ventas realizadas
- **Filtrar por Fecha**: Usa los controles de fecha
- **Ver Detalles**: Doble clic en una venta para ver detalles completos
- **Exportar**: Genera reportes en formato texto

## Personalización para Diferentes Negocios

### Restaurante

- **Categorías**: Entradas, Platos Principales, Bebidas, Postres
- **Productos**: Agregar descripción detallada de platillos
- **Clientes VIP**: Clientes frecuentes con descuentos

### Ferretería

- **Categorías**: Herramientas, Materiales, Tornillería, Pintura
- **Productos**: Incluir marca y especificaciones técnicas
- **Stock**: Control estricto de inventario

### Gimnasio

- **Productos**: Membresías, Suplementos, Accesorios
- **Clientes**: Tipos por plan de membresía
- **Servicios**: Productos como servicios (clases, entrenamientos)

### Farmacia

- **Categorías**: Medicamentos, Cosméticos, Cuidado Personal
- **Control**: Seguimiento estricto de stock por regulaciones
- **Clientes**: Historial médico básico

## Estructura de Datos

### Almacenamiento

Los datos se mantienen en memoria durante la ejecución. Para persistencia permanente, se puede integrar con:

- **Base de datos SQL**: MySQL, PostgreSQL, SQLite
- **Base de datos NoSQL**: MongoDB
- **Archivos**: JSON, XML, CSV

### Modelo de Datos Extensible

Las clases están diseñadas para fácil extensión:

```java
// Ejemplo: Extender Producto para restaurante
public class ProductoRestaurante extends Producto {
    private String ingredientes;
    private int tiempoPreparacion;
    private boolean vegetariano;
    // getters y setters...
}

// Ejemplo: Extender Cliente para gimnasio
public class ClienteGimnasio extends Cliente {
    private LocalDate fechaVencimientoMembresia;
    private String planMembresia;
    private String contactoEmergencia;
    // getters y setters...
}
```

## Desarrollo y Contribución

### Estructura del Código

- **Encapsulamiento**: Todas las propiedades privadas con getters/setters
- **Validación**: Validación de datos en capas de servicio y UI
- **Separación de Responsabilidades**: Modelo, Servicio y Vista separados
- **Documentación**: Javadoc en todas las clases y métodos principales

### Buenas Prácticas Implementadas

- ✅ Programación Orientada a Objetos
- ✅ Patrón MVC (Model-View-Controller)
- ✅ Validación de datos
- ✅ Manejo de errores
- ✅ Interfaz intuitiva
- ✅ Código documentado
- ✅ Extensibilidad

### Para Desarrolladores

```bash
# Ejecutar pruebas
mvn test

# Generar documentación
mvn javadoc:javadoc

# Verificar estilo de código
mvn checkstyle:check
```

## Solución de Problemas

### Problemas Comunes

#### Error: "JavaFX runtime components are missing"

**Solución**: Asegúrate de tener JavaFX en el classpath o usa:

```bash
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp target/classes app.SistemaVentasApp
```

#### Error: "Cannot find or load main class"

**Solución**: Verifica que el proyecto esté compilado correctamente:

```bash
mvn clean compile
```

#### Problemas de Rendimiento

- **Causa**: Muchos productos en inventario
- **Solución**: Implementar paginación o búsqueda más eficiente

### Logs y Depuración

La aplicación muestra errores en ventanas de diálogo. Para depuración más detallada, puedes agregar logging:

```java
import java.util.logging.Logger;
private static final Logger logger = Logger.getLogger(ClaseName.class.getName());
```

## Licencia

Este proyecto es de código abierto y puede ser utilizado libremente para propósitos educativos y comerciales.

## Soporte

Para reportar problemas o sugerir mejoras, puedes:

1. Crear un issue en el repositorio
2. Contactar al desarrollador
3. Contribuir con pull requests

---

**Versión**: 1.0.0  
**Última actualización**: Diciembre 2024  
**Desarrollado con**: Java 17, JavaFX 17, Maven
