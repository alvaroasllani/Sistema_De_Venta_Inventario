# Guía de Instalación - Sistema de Ventas e Inventario

## Requisitos Previos

### 1. Java Development Kit (JDK) 17 o superior
- **Descargar**: https://adoptium.net/es/temurin/releases/
- **Verificar instalación**:
  ```bash
  java -version
  javac -version
  ```

### 2. Apache Maven (Recomendado)
- **Descargar**: https://maven.apache.org/download.cgi
- **Verificar instalación**:
  ```bash
  mvn -version
  ```

## Instalación Paso a Paso

### Opción 1: Instalación Rápida (Windows)

1. **Descargar el proyecto** en una carpeta de tu elección
2. **Abrir terminal** en la carpeta del proyecto
3. **Ejecutar el script**:
   ```cmd
   run.bat
   ```

### Opción 2: Instalación Rápida (Linux/macOS)

1. **Descargar el proyecto** en una carpeta de tu elección
2. **Abrir terminal** en la carpeta del proyecto
3. **Dar permisos al script**:
   ```bash
   chmod +x run.sh
   ```
4. **Ejecutar el script**:
   ```bash
   ./run.sh
   ```

### Opción 3: Instalación Manual

#### 3.1 Compilar el Proyecto
```bash
# Con Maven
mvn clean compile

# O con javac (si no tienes Maven)
javac -cp "src/main/java" -d "target/classes" src/main/java/app/*.java src/main/java/model/*.java src/main/java/service/*.java
```

#### 3.2 Ejecutar la Aplicación
```bash
# Con Maven
mvn javafx:run

# O con Java directamente
java -cp "target/classes" app.SistemaVentasApp
```

### Opción 4: Crear JAR Ejecutable

```bash
# Compilar y empaquetar
mvn clean package

# Ejecutar el JAR
java -jar target/sistema-ventas-inventario-1.0.0.jar
```

## Configuración Inicial

### 1. Primer Inicio
Al ejecutar por primera vez, el sistema:
- Carga datos de ejemplo (productos y clientes de prueba)
- Configura el negocio con valores por defecto
- Muestra el menú principal

### 2. Configurar tu Negocio
1. Clic en "⚙️ Configuración"
2. Completa la información de tu negocio:
   - Nombre del negocio
   - Tipo de negocio
   - Información de contacto
   - Moneda
   - Monto mínimo para clientes VIP

### 3. Configurar Inventario
1. Clic en "📦 Gestión de Inventario"
2. Elimina los productos de ejemplo (opcional)
3. Agrega tus propios productos:
   - ID único
   - Nombre
   - Precio
   - Cantidad en stock
   - Categoría

### 4. Configurar Clientes
1. Clic en "👥 Gestión de Clientes"
2. Agrega clientes frecuentes (opcional)
3. El sistema incluye un "Cliente General" por defecto

## Estructura de Archivos

```
Sistema_De_Venta_Inventario/
├── src/
│   └── main/
│       ├── java/
│       │   ├── app/           # Interfaz gráfica
│       │   ├── model/         # Clases del modelo
│       │   └── service/       # Lógica de negocio
│       └── resources/
│           └── application.properties
├── target/                    # Archivos compilados
├── pom.xml                   # Configuración de Maven
├── README.md                 # Documentación principal
├── INSTALACION.md           # Esta guía
├── run.bat                  # Script para Windows
└── run.sh                   # Script para Linux/macOS
```

## Solución de Problemas

### Error: "Java no está instalado"
**Solución**: 
1. Instala Java 17 desde https://adoptium.net/
2. Asegúrate de que esté en el PATH del sistema
3. Reinicia el terminal

### Error: "JavaFX runtime components are missing"
**Solución**: 
- El proyecto incluye JavaFX como dependencia de Maven
- Si usas Java directamente, asegúrate de tener JavaFX en el classpath

### Error: "No se pudo compilar el proyecto"
**Solución**:
1. Verifica que Java 17+ esté instalado
2. Verifica que Maven esté instalado
3. Ejecuta: `mvn clean compile -X` para más detalles

### Error: "Cannot find or load main class"
**Solución**:
1. Asegúrate de que el proyecto esté compilado
2. Verifica la ruta del classpath
3. Ejecuta desde la carpeta raíz del proyecto

### La aplicación se ejecuta pero no se ve
**Solución**:
1. Verifica que tu sistema soporte JavaFX
2. En algunos sistemas Linux, instala: `sudo apt-get install openjfx`
3. Verifica la configuración de pantalla

## Personalización

### Para Restaurante
1. Cambia el tipo de negocio a "Restaurante"
2. Agrega categorías como: "Entradas", "Platos Principales", "Bebidas"
3. Configura productos con descripciones detalladas

### Para Ferretería
1. Cambia el tipo de negocio a "Ferretería"
2. Agrega categorías como: "Herramientas", "Materiales", "Tornillería"
3. Incluye información técnica en las descripciones

### Para Gimnasio
1. Cambia el tipo de negocio a "Gimnasio"
2. Agrega productos como: "Membresía Mensual", "Suplementos", "Accesorios"
3. Configura tipos de cliente por plan de membresía

## Respaldo de Datos

**IMPORTANTE**: Los datos se almacenan en memoria durante la ejecución. Para conservar información:

1. **Exporta regularmente** los reportes desde "Historial de Ventas"
2. **Anota la configuración** del negocio
3. **Lista los productos** desde la gestión de inventario

### Para Implementar Persistencia (Avanzado)
El sistema está preparado para integrar una base de datos. Consulta el código fuente para:
- Interfaces de repositorio
- Configuración de base de datos en `application.properties`
- Extensiones del modelo de datos

## Soporte Técnico

### Información del Sistema
- **Versión**: 1.0.0
- **Java**: Requiere JDK 17+
- **JavaFX**: 17.0.2
- **Maven**: 3.8+

### Contacto
Para soporte técnico o reportar problemas:
1. Revisa esta guía de instalación
2. Consulta el README.md para uso general
3. Verifica los logs de error en la consola

### Logs de Debug
Para obtener información detallada de errores:
```bash
# Ejecutar con logs detallados
mvn javafx:run -X

# O con Java
java -Djava.util.logging.level=ALL -cp "target/classes" app.SistemaVentasApp
```

## Actualizaciones

### Versiones Futuras
El sistema está diseñado para:
- ✅ Integración con bases de datos
- ✅ Módulos adicionales
- ✅ Reportes avanzados
- ✅ Integración con hardware (impresoras, lectores)
- ✅ API REST para integración con otros sistemas

### Mantener Actualizado
1. Descarga nuevas versiones del proyecto
2. Respalda tu configuración actual
3. Migra datos según las instrucciones de la nueva versión

---

**¡Listo para usar!** 🚀

Una vez instalado, el sistema estará listo para gestionar las ventas e inventario de tu negocio.

