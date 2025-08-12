package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import model.*;
import service.*;

/**
 * Aplicación principal del Sistema de Ventas e Inventario
 * Interfaz gráfica desarrollada en JavaFX
 */
public class SistemaVentasApp extends Application {

    // Servicios del sistema
    private Inventario inventario;
    private VentaService ventaService;
    private ClienteService clienteService;
    private Negocio negocio;

    // Ventana principal
    private Stage primaryStage;

    // Ventanas del sistema
    private InventarioWindow inventarioWindow;
    private VentaWindow ventaWindow;
    private HistorialVentasWindow historialWindow;
    private ClienteWindow clienteWindow;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Inicializar servicios
        inicializarServicios();

        // Crear datos de prueba
        crearDatosPrueba();

        // Configurar ventana principal
        primaryStage.setTitle("Sistema de Ventas e Inventario - " + negocio.getNombre());
        primaryStage.setScene(crearMenuPrincipal());
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();

        // Inicializar ventanas
        inicializarVentanas();
    }

    /**
     * Inicializa todos los servicios del sistema
     */
    private void inicializarServicios() {
        inventario = new Inventario();
        ventaService = new VentaService(inventario);
        clienteService = new ClienteService();
        negocio = new Negocio("Mi Negocio", "Tienda General", "Calle Principal 123", "555-0123", "Propietario");
    }

    /**
     * Crea datos de prueba para demostrar el sistema
     */
    private void crearDatosPrueba() {
        // Productos de ejemplo
        inventario.agregarProducto(new Producto("P001", "Laptop HP", 2500000, 10, "Tecnología"));
        inventario.agregarProducto(new Producto("P002", "Mouse Inalámbrico", 45000, 25, "Tecnología"));
        inventario.agregarProducto(new Producto("P003", "Cuaderno A4", 8500, 50, "Papelería"));
        inventario.agregarProducto(new Producto("P004", "Bolígrafo Azul", 2500, 100, "Papelería"));
        inventario.agregarProducto(new Producto("P005", "Café Molido 500g", 15000, 30, "Alimentos"));

        // Clientes de ejemplo
        clienteService.crearCliente("Ana García", "301-555-0001", "Regular");
        clienteService.crearCliente("Carlos López", "301-555-0002", "VIP");
        clienteService.crearCliente("María Rodríguez", "301-555-0003", "Regular");
    }

    /**
     * Inicializa las ventanas del sistema
     */
    private void inicializarVentanas() {
        inventarioWindow = new InventarioWindow(inventario);
        ventaWindow = new VentaWindow(inventario, ventaService, clienteService);
        historialWindow = new HistorialVentasWindow(ventaService);
        clienteWindow = new ClienteWindow(clienteService);
    }

    /**
     * Crea la interfaz del menú principal
     * 
     * @return Scene con el menú principal
     */
    private Scene crearMenuPrincipal() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título principal
        Label titulo = new Label("Sistema de Ventas e Inventario");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titulo.setStyle("-fx-text-fill: #2c3e50;");

        // Subtítulo con información del negocio
        Label subtitulo = new Label(negocio.getNombre() + " - " + negocio.getTipo());
        subtitulo.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        subtitulo.setStyle("-fx-text-fill: #7f8c8d;");

        // Panel de estadísticas rápidas
        HBox estadisticas = crearPanelEstadisticas();

        // Botones del menú principal
        VBox menuBotones = crearMenuBotones();

        // Información del sistema
        Label infoSistema = new Label("Desarrollado con JavaFX - Versión 1.0");
        infoSistema.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        infoSistema.setStyle("-fx-text-fill: #95a5a6;");

        root.getChildren().addAll(titulo, subtitulo, estadisticas, menuBotones, infoSistema);

        return new Scene(root, 800, 600);
    }

    /**
     * Crea el panel de estadísticas rápidas
     * 
     * @return HBox con estadísticas
     */
    private HBox crearPanelEstadisticas() {
        HBox estadisticas = new HBox(20);
        estadisticas.setAlignment(Pos.CENTER);

        // Estadística de productos
        VBox statsProductos = crearCardEstadistica("Productos",
                String.valueOf(inventario.size()),
                "#3498db");

        // Estadística de clientes
        VBox statsClientes = crearCardEstadistica("Clientes",
                String.valueOf(clienteService.size()),
                "#2ecc71");

        // Estadística de ventas
        VBox statsVentas = crearCardEstadistica("Ventas",
                String.valueOf(ventaService.obtenerTodasLasVentas().size()),
                "#e74c3c");

        // Estadística de valor inventario
        VBox statsInventario = crearCardEstadistica("Valor Inventario",
                String.format("$%.0f", inventario.calcularValorTotalInventario()),
                "#f39c12");

        estadisticas.getChildren().addAll(statsProductos, statsClientes, statsVentas, statsInventario);

        return estadisticas;
    }

    /**
     * Crea una tarjeta de estadística
     * 
     * @param titulo título de la estadística
     * @param valor  valor a mostrar
     * @param color  color de la tarjeta
     * @return VBox con la tarjeta
     */
    private VBox crearCardEstadistica(String titulo, String valor, String color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setStyle(String.format("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);"));
        card.setMinWidth(150);

        Label labelTitulo = new Label(titulo);
        labelTitulo.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        labelTitulo.setStyle("-fx-text-fill: #7f8c8d;");

        Label labelValor = new Label(valor);
        labelValor.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        labelValor.setStyle("-fx-text-fill: " + color + ";");

        card.getChildren().addAll(labelValor, labelTitulo);

        return card;
    }

    /**
     * Crea el menú de botones principales
     * 
     * @return VBox con los botones
     */
    private VBox crearMenuBotones() {
        VBox menuBotones = new VBox(15);
        menuBotones.setAlignment(Pos.CENTER);
        menuBotones.setMaxWidth(400);

        // Botón Gestión de Inventario
        Button btnInventario = crearBotonMenu("📦 Gestión de Inventario",
                "Agregar, editar y consultar productos");
        btnInventario.setOnAction(e -> inventarioWindow.mostrar());

        // Botón Registrar Venta
        Button btnVenta = crearBotonMenu("💰 Registrar Venta",
                "Procesar nuevas ventas");
        btnVenta.setOnAction(e -> ventaWindow.mostrar());

        // Botón Historial de Ventas
        Button btnHistorial = crearBotonMenu("📊 Historial de Ventas",
                "Ver reportes y estadísticas");
        btnHistorial.setOnAction(e -> historialWindow.mostrar());

        // Botón Gestión de Clientes
        Button btnClientes = crearBotonMenu("👥 Gestión de Clientes",
                "Administrar información de clientes");
        btnClientes.setOnAction(e -> clienteWindow.mostrar());

        // Botón Configuración
        Button btnConfiguracion = crearBotonMenu("⚙️ Configuración",
                "Configurar datos del negocio");
        btnConfiguracion.setOnAction(e -> mostrarConfiguracion());

        // Botón Salir
        Button btnSalir = crearBotonMenu("🚪 Salir",
                "Cerrar el sistema");
        btnSalir.setOnAction(e -> {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar Salida");
            confirmacion.setHeaderText("¿Desea salir del sistema?");
            confirmacion.setContentText("Se perderán los datos no guardados.");

            if (confirmacion.showAndWait().get() == ButtonType.OK) {
                primaryStage.close();
            }
        });

        menuBotones.getChildren().addAll(btnInventario, btnVenta, btnHistorial,
                btnClientes, btnConfiguracion, btnSalir);

        return menuBotones;
    }

    /**
     * Crea un botón del menú principal
     * 
     * @param texto       texto principal del botón
     * @param descripcion descripción del botón
     * @return Button configurado
     */
    private Button crearBotonMenu(String texto, String descripcion) {
        Button boton = new Button(texto);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setPrefHeight(60);
        boton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        boton.setStyle("-fx-background-color: white; " +
                "-fx-border-color: #bdc3c7; " +
                "-fx-border-radius: 5; " +
                "-fx-background-radius: 5; " +
                "-fx-cursor: hand;");

        // Efectos hover
        boton.setOnMouseEntered(e -> boton.setStyle("-fx-background-color: #ecf0f1; " +
                "-fx-border-color: #3498db; " +
                "-fx-border-radius: 5; " +
                "-fx-background-radius: 5; " +
                "-fx-cursor: hand;"));

        boton.setOnMouseExited(e -> boton.setStyle("-fx-background-color: white; " +
                "-fx-border-color: #bdc3c7; " +
                "-fx-border-radius: 5; " +
                "-fx-background-radius: 5; " +
                "-fx-cursor: hand;"));

        // Tooltip con descripción
        Tooltip tooltip = new Tooltip(descripcion);
        boton.setTooltip(tooltip);

        return boton;
    }

    /**
     * Muestra la ventana de configuración del negocio
     */
    private void mostrarConfiguracion() {
        ConfiguracionWindow configWindow = new ConfiguracionWindow(negocio);
        configWindow.mostrar();

        // Actualizar título si cambió el nombre del negocio
        primaryStage.setTitle("Sistema de Ventas e Inventario - " + negocio.getNombre());
    }

    /**
     * Actualiza las estadísticas del menú principal
     */
    public void actualizarEstadisticas() {
        primaryStage.setScene(crearMenuPrincipal());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
