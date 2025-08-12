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

import model.Producto;
import service.Inventario;

import java.util.Optional;

/**
 * Ventana para gestión del inventario de productos
 * Permite agregar, editar, eliminar y consultar productos
 */
public class InventarioWindow {

    private Inventario inventario;
    private Stage stage;
    private TableView<Producto> tablaProductos;
    private ObservableList<Producto> listaProductos;
    private TextField txtBuscar;
    private ComboBox<String> cbCategoria;

    public InventarioWindow(Inventario inventario) {
        this.inventario = inventario;
        this.listaProductos = FXCollections.observableArrayList();
        inicializarVentana();
    }

    /**
     * Inicializa la ventana de inventario
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Gestión de Inventario");
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        Label titulo = new Label("Gestión de Inventario");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titulo.setStyle("-fx-text-fill: #2c3e50;");

        // Panel de búsqueda y filtros
        HBox panelBusqueda = crearPanelBusqueda();

        // Panel de estadísticas
        HBox panelEstadisticas = crearPanelEstadisticas();

        // Tabla de productos
        tablaProductos = crearTablaProductos();

        // Panel de botones
        HBox panelBotones = crearPanelBotones();

        root.getChildren().addAll(titulo, panelBusqueda, panelEstadisticas,
                tablaProductos, panelBotones);

        Scene scene = new Scene(root);
        stage.setScene(scene);

        // Cargar datos iniciales
        actualizarTabla();
        actualizarCategorias();
    }

    /**
     * Crea el panel de búsqueda y filtros
     */
    private HBox crearPanelBusqueda() {
        HBox panel = new HBox(10);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Campo de búsqueda
        Label lblBuscar = new Label("Buscar:");
        txtBuscar = new TextField();
        txtBuscar.setPromptText("Buscar por nombre...");
        txtBuscar.setPrefWidth(200);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarProductos());

        // Filtro por categoría
        Label lblCategoria = new Label("Categoría:");
        cbCategoria = new ComboBox<>();
        cbCategoria.setPrefWidth(150);
        cbCategoria.setOnAction(e -> filtrarProductos());

        // Botón limpiar filtros
        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.setOnAction(e -> limpiarFiltros());

        panel.getChildren().addAll(lblBuscar, txtBuscar, lblCategoria, cbCategoria, btnLimpiar);

        return panel;
    }

    /**
     * Crea el panel de estadísticas del inventario
     */
    private HBox crearPanelEstadisticas() {
        HBox panel = new HBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(10));

        // Estadísticas
        Label lblTotalProductos = new Label("Total Productos: " + inventario.size());
        lblTotalProductos.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498db;");

        Label lblTotalItems = new Label("Total Items: " +
                inventario.obtenerTodosLosProductos().stream()
                        .mapToInt(Producto::getCantidadEnStock)
                        .sum());
        lblTotalItems.setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71;");

        Label lblValorInventario = new Label(String.format("Valor Total: $%.2f",
                inventario.calcularValorTotalInventario()));
        lblValorInventario.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c;");

        Label lblStockBajo = new Label("Stock Bajo: " + inventario.obtenerProductosStockBajo(5).size());
        lblStockBajo.setStyle("-fx-font-weight: bold; -fx-text-fill: #f39c12;");

        panel.getChildren().addAll(lblTotalProductos, lblTotalItems, lblValorInventario, lblStockBajo);

        return panel;
    }

    /**
     * Crea la tabla de productos
     */
    private TableView<Producto> crearTablaProductos() {
        TableView<Producto> tabla = new TableView<>();
        tabla.setPrefHeight(300);

        // Columnas de la tabla
        TableColumn<Producto, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(200);

        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCategoria.setPrefWidth(120);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecio.setPrefWidth(100);
        colPrecio.setCellFactory(col -> new TableCell<Producto, Double>() {
            @Override
            protected void updateItem(Double precio, boolean empty) {
                super.updateItem(precio, empty);
                if (empty || precio == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", precio));
                }
            }
        });

        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("cantidadEnStock"));
        colStock.setPrefWidth(80);
        colStock.setCellFactory(col -> new TableCell<Producto, Integer>() {
            @Override
            protected void updateItem(Integer stock, boolean empty) {
                super.updateItem(stock, empty);
                if (empty || stock == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(stock.toString());
                    if (stock <= 5) {
                        setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828;");
                    } else if (stock <= 10) {
                        setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #ef6c00;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        TableColumn<Producto, Double> colValor = new TableColumn<>("Valor Inventario");
        colValor.setCellValueFactory(
                cellData -> new SimpleDoubleProperty(cellData.getValue().getValorInventario()).asObject());
        colValor.setPrefWidth(120);
        colValor.setCellFactory(col -> new TableCell<Producto, Double>() {
            @Override
            protected void updateItem(Double valor, boolean empty) {
                super.updateItem(valor, empty);
                if (empty || valor == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", valor));
                }
            }
        });

        tabla.getColumns().addAll(colId, colNombre, colCategoria, colPrecio, colStock, colValor);
        tabla.setItems(listaProductos);

        return tabla;
    }

    /**
     * Crea el panel de botones de acción
     */
    private HBox crearPanelBotones() {
        HBox panel = new HBox(10);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(10));

        Button btnAgregar = new Button("➕ Agregar Producto");
        btnAgregar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAgregar.setOnAction(e -> mostrarFormularioProducto(null));

        Button btnEditar = new Button("✏️ Editar");
        btnEditar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEditar.setOnAction(e -> editarProductoSeleccionado());

        Button btnEliminar = new Button("🗑️ Eliminar");
        btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setOnAction(e -> eliminarProductoSeleccionado());

        Button btnActualizar = new Button("🔄 Actualizar");
        btnActualizar.setOnAction(e -> {
            actualizarTabla();
            actualizarCategorias();
        });

        Button btnCerrar = new Button("❌ Cerrar");
        btnCerrar.setOnAction(e -> stage.close());

        panel.getChildren().addAll(btnAgregar, btnEditar, btnEliminar, btnActualizar, btnCerrar);

        return panel;
    }

    /**
     * Muestra el formulario para agregar o editar un producto
     */
    private void mostrarFormularioProducto(Producto producto) {
        ProductoFormWindow form = new ProductoFormWindow(producto, inventario);
        if (form.mostrar()) {
            actualizarTabla();
            actualizarCategorias();
        }
    }

    /**
     * Edita el producto seleccionado en la tabla
     */
    private void editarProductoSeleccionado() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un producto para editar.");
            return;
        }

        mostrarFormularioProducto(seleccionado);
    }

    /**
     * Elimina el producto seleccionado
     */
    private void eliminarProductoSeleccionado() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un producto para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar producto?");
        confirmacion.setContentText("¿Está seguro de que desea eliminar el producto '" +
                seleccionado.getNombre() + "'?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            if (inventario.eliminarProducto(seleccionado.getId())) {
                actualizarTabla();
                actualizarCategorias();
                mostrarInformacion("Éxito", "Producto eliminado correctamente.");
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el producto.");
            }
        }
    }

    /**
     * Filtra los productos según los criterios de búsqueda
     */
    private void filtrarProductos() {
        String textoBusqueda = txtBuscar.getText().toLowerCase();
        String categoriaSeleccionada = cbCategoria.getValue();

        listaProductos.clear();

        inventario.obtenerTodosLosProductos().stream()
                .filter(p -> textoBusqueda.isEmpty() ||
                        p.getNombre().toLowerCase().contains(textoBusqueda))
                .filter(p -> categoriaSeleccionada == null ||
                        categoriaSeleccionada.equals("Todas") ||
                        p.getCategoria().equals(categoriaSeleccionada))
                .forEach(listaProductos::add);
    }

    /**
     * Limpia todos los filtros de búsqueda
     */
    private void limpiarFiltros() {
        txtBuscar.clear();
        cbCategoria.setValue("Todas");
        actualizarTabla();
    }

    /**
     * Actualiza la tabla con todos los productos
     */
    private void actualizarTabla() {
        listaProductos.clear();
        listaProductos.addAll(inventario.obtenerTodosLosProductos());
    }

    /**
     * Actualiza el ComboBox de categorías
     */
    private void actualizarCategorias() {
        cbCategoria.getItems().clear();
        cbCategoria.getItems().add("Todas");
        cbCategoria.getItems().addAll(inventario.obtenerCategorias());
        cbCategoria.setValue("Todas");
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
     * Muestra la ventana de inventario
     */
    public void mostrar() {
        actualizarTabla();
        actualizarCategorias();
        stage.show();
    }
}
