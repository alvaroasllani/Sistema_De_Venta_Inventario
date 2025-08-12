package app;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import model.*;
import service.*;

import java.util.Optional;

/**
 * Ventana para registrar nuevas ventas
 * Permite seleccionar productos, cliente y procesar la venta
 */
public class VentaWindow {

    private Inventario inventario;
    private VentaService ventaService;
    private ClienteService clienteService;
    private Stage stage;

    // Venta actual
    private Venta ventaActual;
    private ObservableList<ItemVenta> itemsVenta;

    // Controles de la interfaz
    private ComboBox<Cliente> cbCliente;
    private ComboBox<String> cbMetodoPago;
    private TableView<Producto> tablaProductos;
    private TableView<ItemVenta> tablaVenta;
    private Label lblTotal;
    private TextField txtBuscarProducto;
    private ComboBox<String> cbCategoriaFiltro;

    public VentaWindow(Inventario inventario, VentaService ventaService, ClienteService clienteService) {
        this.inventario = inventario;
        this.ventaService = ventaService;
        this.clienteService = clienteService;
        this.itemsVenta = FXCollections.observableArrayList();
        inicializarVentana();
    }

    /**
     * Inicializa la ventana de ventas
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Registrar Nueva Venta");
        stage.setMaximized(true);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        VBox topPanel = crearPanelSuperior();
        root.setTop(topPanel);

        // Panel central con productos y venta
        HBox centerPanel = crearPanelCentral();
        root.setCenter(centerPanel);

        // Panel inferior con total y botones
        VBox bottomPanel = crearPanelInferior();
        root.setBottom(bottomPanel);

        Scene scene = new Scene(root);
        stage.setScene(scene);

        // Inicializar nueva venta
        nuevaVenta();
    }

    /**
     * Crea el panel superior con título y selección de cliente
     */
    private VBox crearPanelSuperior() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        // Título
        Label titulo = new Label("Registrar Nueva Venta");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titulo.setStyle("-fx-text-fill: #2c3e50;");

        // Panel de información de venta
        HBox infoVenta = new HBox(20);
        infoVenta.setAlignment(Pos.CENTER_LEFT);
        infoVenta.setPadding(new Insets(10));
        infoVenta.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Selección de cliente
        Label lblCliente = new Label("Cliente:");
        lblCliente.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        cbCliente = new ComboBox<>();
        cbCliente.setPrefWidth(200);
        cbCliente.setPromptText("Seleccionar cliente");

        // Método de pago
        Label lblMetodoPago = new Label("Método de Pago:");
        lblMetodoPago.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        cbMetodoPago = new ComboBox<>();
        cbMetodoPago.getItems().addAll("Efectivo", "Tarjeta de Crédito", "Tarjeta de Débito", "Transferencia");
        cbMetodoPago.setValue("Efectivo");
        cbMetodoPago.setPrefWidth(150);

        // ID de venta
        Label lblIdVenta = new Label("ID Venta: " + (ventaActual != null ? ventaActual.getId() : "N/A"));
        lblIdVenta.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        lblIdVenta.setStyle("-fx-text-fill: #7f8c8d;");

        infoVenta.getChildren().addAll(lblCliente, cbCliente, lblMetodoPago, cbMetodoPago, lblIdVenta);

        panel.getChildren().addAll(titulo, infoVenta);

        return panel;
    }

    /**
     * Crea el panel central con las tablas de productos y venta
     */
    private HBox crearPanelCentral() {
        HBox panel = new HBox(10);
        panel.setPrefHeight(400);

        // Panel izquierdo - Productos disponibles
        VBox panelProductos = crearPanelProductos();
        panelProductos.setPrefWidth(500);

        // Panel derecho - Items de la venta
        VBox panelVenta = crearPanelVenta();
        panelVenta.setPrefWidth(400);

        panel.getChildren().addAll(panelProductos, panelVenta);

        return panel;
    }

    /**
     * Crea el panel de productos disponibles
     */
    private VBox crearPanelProductos() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Título
        Label titulo = new Label("Productos Disponibles");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Panel de búsqueda
        HBox busqueda = new HBox(10);
        busqueda.setAlignment(Pos.CENTER_LEFT);

        txtBuscarProducto = new TextField();
        txtBuscarProducto.setPromptText("Buscar producto...");
        txtBuscarProducto.setPrefWidth(200);
        txtBuscarProducto.textProperty().addListener((obs, oldVal, newVal) -> filtrarProductos());

        cbCategoriaFiltro = new ComboBox<>();
        cbCategoriaFiltro.setPrefWidth(120);
        cbCategoriaFiltro.setPromptText("Categoría");
        cbCategoriaFiltro.setOnAction(e -> filtrarProductos());

        Button btnLimpiarFiltro = new Button("Limpiar");
        btnLimpiarFiltro.setOnAction(e -> limpiarFiltrosProductos());

        busqueda.getChildren().addAll(txtBuscarProducto, cbCategoriaFiltro, btnLimpiarFiltro);

        // Tabla de productos
        tablaProductos = crearTablaProductos();

        // Botón agregar
        Button btnAgregarItem = new Button("➕ Agregar a Venta");
        btnAgregarItem.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAgregarItem.setOnAction(e -> agregarProductoAVenta());

        panel.getChildren().addAll(titulo, busqueda, tablaProductos, btnAgregarItem);

        return panel;
    }

    /**
     * Crea la tabla de productos disponibles
     */
    private TableView<Producto> crearTablaProductos() {
        TableView<Producto> tabla = new TableView<>();
        tabla.setPrefHeight(250);

        TableColumn<Producto, String> colNombre = new TableColumn<>("Producto");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(180);

        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCategoria.setPrefWidth(100);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecio.setPrefWidth(80);
        colPrecio.setCellFactory(col -> new TableCell<Producto, Double>() {
            @Override
            protected void updateItem(Double precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null : String.format("$%.2f", precio));
            }
        });

        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("cantidadEnStock"));
        colStock.setPrefWidth(60);
        colStock.setCellFactory(col -> new TableCell<Producto, Integer>() {
            @Override
            protected void updateItem(Integer stock, boolean empty) {
                super.updateItem(stock, empty);
                if (!empty && stock != null) {
                    setText(stock.toString());
                    if (stock == 0) {
                        setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828;");
                    } else if (stock <= 5) {
                        setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #ef6c00;");
                    } else {
                        setStyle("");
                    }
                } else {
                    setText(null);
                    setStyle("");
                }
            }
        });

        tabla.getColumns().addAll(colNombre, colCategoria, colPrecio, colStock);

        // Doble clic para agregar
        tabla.setRowFactory(tv -> {
            TableRow<Producto> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    agregarProductoAVenta();
                }
            });
            return row;
        });

        return tabla;
    }

    /**
     * Crea el panel de items de la venta
     */
    private VBox crearPanelVenta() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Título
        Label titulo = new Label("Items de la Venta");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Tabla de venta
        tablaVenta = crearTablaVenta();

        // Botones de acción
        HBox botonesVenta = new HBox(10);
        botonesVenta.setAlignment(Pos.CENTER);

        Button btnEliminarItem = new Button("🗑️ Eliminar");
        btnEliminarItem.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnEliminarItem.setOnAction(e -> eliminarItemVenta());

        Button btnModificarCantidad = new Button("✏️ Modificar");
        btnModificarCantidad.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        btnModificarCantidad.setOnAction(e -> modificarCantidadItem());

        botonesVenta.getChildren().addAll(btnEliminarItem, btnModificarCantidad);

        panel.getChildren().addAll(titulo, tablaVenta, botonesVenta);

        return panel;
    }

    /**
     * Crea la tabla de items de venta
     */
    private TableView<ItemVenta> crearTablaVenta() {
        TableView<ItemVenta> tabla = new TableView<>();
        tabla.setPrefHeight(250);
        tabla.setItems(itemsVenta);

        TableColumn<ItemVenta, String> colProducto = new TableColumn<>("Producto");
        colProducto.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getProducto().getNombre()));
        colProducto.setPrefWidth(150);

        TableColumn<ItemVenta, Integer> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colCantidad.setPrefWidth(80);

        TableColumn<ItemVenta, Double> colPrecioUnit = new TableColumn<>("Precio Unit.");
        colPrecioUnit.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colPrecioUnit.setPrefWidth(80);
        colPrecioUnit.setCellFactory(col -> new TableCell<ItemVenta, Double>() {
            @Override
            protected void updateItem(Double precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null : String.format("$%.2f", precio));
            }
        });

        TableColumn<ItemVenta, Double> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setPrefWidth(90);
        colSubtotal.setCellFactory(col -> new TableCell<ItemVenta, Double>() {
            @Override
            protected void updateItem(Double subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                setText(empty || subtotal == null ? null : String.format("$%.2f", subtotal));
            }
        });

        tabla.getColumns().addAll(colProducto, colCantidad, colPrecioUnit, colSubtotal);

        return tabla;
    }

    /**
     * Crea el panel inferior con total y botones
     */
    private VBox crearPanelInferior() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        // Panel de total
        HBox panelTotal = new HBox(10);
        panelTotal.setAlignment(Pos.CENTER_RIGHT);
        panelTotal.setPadding(new Insets(10));
        panelTotal.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        Label lblTotalTexto = new Label("TOTAL:");
        lblTotalTexto.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        lblTotal = new Label("$0.00");
        lblTotal.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        lblTotal.setStyle("-fx-text-fill: #2ecc71;");

        panelTotal.getChildren().addAll(lblTotalTexto, lblTotal);

        // Botones principales
        HBox botones = new HBox(15);
        botones.setAlignment(Pos.CENTER);

        Button btnNuevaVenta = new Button("🆕 Nueva Venta");
        btnNuevaVenta.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnNuevaVenta.setPrefWidth(120);
        btnNuevaVenta.setOnAction(e -> nuevaVenta());

        Button btnProcesarVenta = new Button("💰 Procesar Venta");
        btnProcesarVenta.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnProcesarVenta.setPrefWidth(120);
        btnProcesarVenta.setOnAction(e -> procesarVenta());

        Button btnCancelarVenta = new Button("❌ Cancelar");
        btnCancelarVenta.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancelarVenta.setPrefWidth(120);
        btnCancelarVenta.setOnAction(e -> cancelarVenta());

        Button btnCerrar = new Button("🚪 Cerrar");
        btnCerrar.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCerrar.setPrefWidth(120);
        btnCerrar.setOnAction(e -> stage.close());

        botones.getChildren().addAll(btnNuevaVenta, btnProcesarVenta, btnCancelarVenta, btnCerrar);

        panel.getChildren().addAll(panelTotal, botones);

        return panel;
    }

    /**
     * Inicia una nueva venta
     */
    private void nuevaVenta() {
        ventaActual = ventaService.crearVenta(null);
        itemsVenta.clear();
        actualizarTotal();
        cargarDatos();
    }

    /**
     * Carga los datos iniciales
     */
    private void cargarDatos() {
        // Cargar clientes
        cbCliente.setItems(FXCollections.observableArrayList(clienteService.obtenerTodosLosClientes()));
        cbCliente.setValue(clienteService.obtenerClienteGeneral());

        // Cargar productos
        tablaProductos.setItems(FXCollections.observableArrayList(inventario.obtenerTodosLosProductos()));

        // Cargar categorías
        cbCategoriaFiltro.setItems(FXCollections.observableArrayList(inventario.obtenerCategorias()));
    }

    /**
     * Agrega un producto seleccionado a la venta
     */
    private void agregarProductoAVenta() {
        Producto productoSeleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (productoSeleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un producto.");
            return;
        }

        if (productoSeleccionado.getCantidadEnStock() == 0) {
            mostrarAlerta("Sin stock", "El producto seleccionado no tiene stock disponible.");
            return;
        }

        // Solicitar cantidad
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Cantidad");
        dialog.setHeaderText("Agregar producto a la venta");
        dialog.setContentText("Cantidad (Stock disponible: " + productoSeleccionado.getCantidadEnStock() + "):");

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            try {
                int cantidad = Integer.parseInt(resultado.get());
                if (cantidad <= 0) {
                    mostrarAlerta("Cantidad inválida", "La cantidad debe ser mayor a 0.");
                    return;
                }

                if (cantidad > productoSeleccionado.getCantidadEnStock()) {
                    mostrarAlerta("Stock insuficiente", "No hay suficiente stock disponible.");
                    return;
                }

                // Verificar si el producto ya está en la venta
                Optional<ItemVenta> itemExistente = itemsVenta.stream()
                        .filter(item -> item.getProducto().getId().equals(productoSeleccionado.getId()))
                        .findFirst();

                if (itemExistente.isPresent()) {
                    // Actualizar cantidad
                    ItemVenta item = itemExistente.get();
                    int nuevaCantidad = item.getCantidad() + cantidad;
                    if (nuevaCantidad > productoSeleccionado.getCantidadEnStock()) {
                        mostrarAlerta("Stock insuficiente", "La cantidad total excede el stock disponible.");
                        return;
                    }
                    item.setCantidad(nuevaCantidad);
                    tablaVenta.refresh();
                } else {
                    // Agregar nuevo item
                    ItemVenta nuevoItem = new ItemVenta(productoSeleccionado, cantidad);
                    itemsVenta.add(nuevoItem);
                }

                actualizarTotal();

            } catch (NumberFormatException e) {
                mostrarAlerta("Formato inválido", "Por favor ingrese un número válido.");
            }
        }
    }

    /**
     * Elimina un item de la venta
     */
    private void eliminarItemVenta() {
        ItemVenta itemSeleccionado = tablaVenta.getSelectionModel().getSelectedItem();
        if (itemSeleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un item para eliminar.");
            return;
        }

        itemsVenta.remove(itemSeleccionado);
        actualizarTotal();
    }

    /**
     * Modifica la cantidad de un item
     */
    private void modificarCantidadItem() {
        ItemVenta itemSeleccionado = tablaVenta.getSelectionModel().getSelectedItem();
        if (itemSeleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un item para modificar.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.valueOf(itemSeleccionado.getCantidad()));
        dialog.setTitle("Modificar Cantidad");
        dialog.setHeaderText("Modificar cantidad del producto");
        dialog.setContentText("Nueva cantidad (Stock disponible: " +
                itemSeleccionado.getProducto().getCantidadEnStock() + "):");

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            try {
                int nuevaCantidad = Integer.parseInt(resultado.get());
                if (nuevaCantidad <= 0) {
                    mostrarAlerta("Cantidad inválida", "La cantidad debe ser mayor a 0.");
                    return;
                }

                if (nuevaCantidad > itemSeleccionado.getProducto().getCantidadEnStock()) {
                    mostrarAlerta("Stock insuficiente", "No hay suficiente stock disponible.");
                    return;
                }

                itemSeleccionado.setCantidad(nuevaCantidad);
                tablaVenta.refresh();
                actualizarTotal();

            } catch (NumberFormatException e) {
                mostrarAlerta("Formato inválido", "Por favor ingrese un número válido.");
            }
        }
    }

    /**
     * Procesa la venta actual
     */
    private void procesarVenta() {
        if (itemsVenta.isEmpty()) {
            mostrarAlerta("Venta vacía", "Agregue al menos un producto a la venta.");
            return;
        }

        try {
            Cliente clienteSeleccionado = cbCliente.getValue();
            String metodoPago = cbMetodoPago.getValue();

            // Procesar la venta
            Venta ventaProcesada = ventaService.procesarVenta(clienteSeleccionado, itemsVenta, metodoPago);

            if (ventaProcesada != null) {
                mostrarInformacion("Venta Procesada",
                        String.format("Venta %s procesada correctamente.\\nTotal: $%.2f",
                                ventaProcesada.getId(), ventaProcesada.getTotal()));

                // Actualizar tabla de productos para reflejar el stock actualizado
                tablaProductos.refresh();

                // Iniciar nueva venta
                nuevaVenta();
            }

        } catch (RuntimeException e) {
            mostrarAlerta("Error al procesar venta", e.getMessage());
        }
    }

    /**
     * Cancela la venta actual
     */
    private void cancelarVenta() {
        if (!itemsVenta.isEmpty()) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Cancelar Venta");
            confirmacion.setHeaderText("¿Cancelar la venta actual?");
            confirmacion.setContentText("Se perderán todos los items agregados.");

            if (confirmacion.showAndWait().get() == ButtonType.OK) {
                nuevaVenta();
            }
        }
    }

    /**
     * Actualiza el total de la venta
     */
    private void actualizarTotal() {
        double total = itemsVenta.stream().mapToDouble(ItemVenta::getSubtotal).sum();
        lblTotal.setText(String.format("$%.2f", total));
    }

    /**
     * Filtra los productos según los criterios
     */
    private void filtrarProductos() {
        String textoBusqueda = txtBuscarProducto.getText().toLowerCase();
        String categoriaSeleccionada = cbCategoriaFiltro.getValue();

        ObservableList<Producto> productosFiltrados = FXCollections.observableArrayList();

        inventario.obtenerTodosLosProductos().stream()
                .filter(p -> textoBusqueda.isEmpty() || p.getNombre().toLowerCase().contains(textoBusqueda))
                .filter(p -> categoriaSeleccionada == null || p.getCategoria().equals(categoriaSeleccionada))
                .forEach(productosFiltrados::add);

        tablaProductos.setItems(productosFiltrados);
    }

    /**
     * Limpia los filtros de productos
     */
    private void limpiarFiltrosProductos() {
        txtBuscarProducto.clear();
        cbCategoriaFiltro.setValue(null);
        tablaProductos.setItems(FXCollections.observableArrayList(inventario.obtenerTodosLosProductos()));
    }

    /**
     * Muestra una alerta de error
     */
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    /**
     * Muestra una alerta de información
     */
    private void mostrarInformacion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    /**
     * Muestra la ventana de ventas
     */
    public void mostrar() {
        cargarDatos();
        stage.show();
    }
}
