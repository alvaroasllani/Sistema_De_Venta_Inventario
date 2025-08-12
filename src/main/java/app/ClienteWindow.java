package app;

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

import model.Cliente;
import service.ClienteService;

import java.util.Optional;

/**
 * Ventana para gestión de clientes
 * Permite agregar, editar, eliminar y consultar clientes
 */
public class ClienteWindow {

    private ClienteService clienteService;
    private Stage stage;
    private TableView<Cliente> tablaClientes;
    private ObservableList<Cliente> listaClientes;
    private TextField txtBuscar;
    private ComboBox<String> cbTipoCliente;

    public ClienteWindow(ClienteService clienteService) {
        this.clienteService = clienteService;
        this.listaClientes = FXCollections.observableArrayList();
        inicializarVentana();
    }

    /**
     * Inicializa la ventana de clientes
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Gestión de Clientes");
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        Label titulo = new Label("Gestión de Clientes");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titulo.setStyle("-fx-text-fill: #2c3e50;");

        // Panel de búsqueda
        HBox panelBusqueda = crearPanelBusqueda();

        // Panel de estadísticas
        HBox panelEstadisticas = crearPanelEstadisticas();

        // Tabla de clientes
        tablaClientes = crearTablaClientes();

        // Panel de botones
        HBox panelBotones = crearPanelBotones();

        root.getChildren().addAll(titulo, panelBusqueda, panelEstadisticas,
                tablaClientes, panelBotones);

        Scene scene = new Scene(root);
        stage.setScene(scene);

        // Cargar datos iniciales
        actualizarTabla();
        actualizarTiposCliente();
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
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarClientes());

        // Filtro por tipo
        Label lblTipo = new Label("Tipo:");
        cbTipoCliente = new ComboBox<>();
        cbTipoCliente.setPrefWidth(150);
        cbTipoCliente.setOnAction(e -> filtrarClientes());

        // Botón limpiar filtros
        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.setOnAction(e -> limpiarFiltros());

        panel.getChildren().addAll(lblBuscar, txtBuscar, lblTipo, cbTipoCliente, btnLimpiar);

        return panel;
    }

    /**
     * Crea el panel de estadísticas de clientes
     */
    private HBox crearPanelEstadisticas() {
        HBox panel = new HBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(10));

        // Total clientes
        Label lblTotalClientes = new Label("Total Clientes: " + (clienteService.size()));
        lblTotalClientes.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498db;");

        // Clientes VIP (ejemplo con monto mínimo de 100,000)
        Label lblClientesVIP = new Label("Clientes VIP: " +
                clienteService.obtenerClientesVIP(100000).size());
        lblClientesVIP.setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71;");

        // Total compras de todos los clientes
        double totalCompras = clienteService.obtenerTodosLosClientes().stream()
                .filter(c -> !"C0000".equals(c.getId()))
                .mapToDouble(Cliente::getTotalCompras)
                .sum();
        Label lblTotalCompras = new Label(String.format("Total Compras: $%.2f", totalCompras));
        lblTotalCompras.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c;");

        // Promedio compras por cliente
        double promedioCompras = clienteService.size() > 0 ? totalCompras / clienteService.size() : 0;
        Label lblPromedioCompras = new Label(String.format("Promedio: $%.2f", promedioCompras));
        lblPromedioCompras.setStyle("-fx-font-weight: bold; -fx-text-fill: #f39c12;");

        panel.getChildren().addAll(lblTotalClientes, lblClientesVIP, lblTotalCompras, lblPromedioCompras);

        return panel;
    }

    /**
     * Crea la tabla de clientes
     */
    private TableView<Cliente> crearTablaClientes() {
        TableView<Cliente> tabla = new TableView<>();
        tabla.setPrefHeight(300);
        tabla.setItems(listaClientes);

        // Columna ID
        TableColumn<Cliente, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);

        // Columna Nombre
        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(180);

        // Columna Contacto
        TableColumn<Cliente, String> colContacto = new TableColumn<>("Contacto");
        colContacto.setCellValueFactory(new PropertyValueFactory<>("contacto"));
        colContacto.setPrefWidth(120);

        // Columna Tipo
        TableColumn<Cliente, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoCliente"));
        colTipo.setPrefWidth(100);
        colTipo.setCellFactory(col -> new TableCell<Cliente, String>() {
            @Override
            protected void updateItem(String tipo, boolean empty) {
                super.updateItem(tipo, empty);
                if (empty || tipo == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(tipo);
                    if ("VIP".equals(tipo)) {
                        setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        // Columna Email
        TableColumn<Cliente, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(150);

        // Columna Total Compras
        TableColumn<Cliente, Double> colTotalCompras = new TableColumn<>("Total Compras");
        colTotalCompras.setCellValueFactory(new PropertyValueFactory<>("totalCompras"));
        colTotalCompras.setPrefWidth(120);
        colTotalCompras.setCellFactory(col -> new TableCell<Cliente, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", total));
                    if (total >= 100000) {
                        setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71;");
                    }
                }
            }
        });

        // Columna Fecha Registro
        TableColumn<Cliente, String> colFechaRegistro = new TableColumn<>("Fecha Registro");
        colFechaRegistro.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getFechaRegistro().toString()));
        colFechaRegistro.setPrefWidth(120);

        tabla.getColumns().addAll(colId, colNombre, colContacto, colTipo,
                colEmail, colTotalCompras, colFechaRegistro);

        return tabla;
    }

    /**
     * Crea el panel de botones de acción
     */
    private HBox crearPanelBotones() {
        HBox panel = new HBox(10);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(10));

        Button btnAgregar = new Button("➕ Agregar Cliente");
        btnAgregar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAgregar.setOnAction(e -> mostrarFormularioCliente(null));

        Button btnEditar = new Button("✏️ Editar");
        btnEditar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEditar.setOnAction(e -> editarClienteSeleccionado());

        Button btnEliminar = new Button("🗑️ Eliminar");
        btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setOnAction(e -> eliminarClienteSeleccionado());

        Button btnVerHistorial = new Button("📊 Ver Historial");
        btnVerHistorial.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        btnVerHistorial.setOnAction(e -> verHistorialCliente());

        Button btnActualizar = new Button("🔄 Actualizar");
        btnActualizar.setOnAction(e -> {
            actualizarTabla();
            actualizarTiposCliente();
        });

        Button btnCerrar = new Button("❌ Cerrar");
        btnCerrar.setOnAction(e -> stage.close());

        panel.getChildren().addAll(btnAgregar, btnEditar, btnEliminar,
                btnVerHistorial, btnActualizar, btnCerrar);

        return panel;
    }

    /**
     * Muestra el formulario para agregar o editar un cliente
     */
    private void mostrarFormularioCliente(Cliente cliente) {
        ClienteFormWindow form = new ClienteFormWindow(cliente, clienteService);
        if (form.mostrar()) {
            actualizarTabla();
            actualizarTiposCliente();
        }
    }

    /**
     * Edita el cliente seleccionado
     */
    private void editarClienteSeleccionado() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un cliente para editar.");
            return;
        }

        if ("C0000".equals(seleccionado.getId())) {
            mostrarAlerta("Acción no permitida", "No se puede editar el cliente general del sistema.");
            return;
        }

        mostrarFormularioCliente(seleccionado);
    }

    /**
     * Elimina el cliente seleccionado
     */
    private void eliminarClienteSeleccionado() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un cliente para eliminar.");
            return;
        }

        if ("C0000".equals(seleccionado.getId())) {
            mostrarAlerta("Acción no permitida", "No se puede eliminar el cliente general del sistema.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar cliente?");
        confirmacion.setContentText("¿Está seguro de que desea eliminar el cliente '" +
                seleccionado.getNombre() + "'?\\n\\n" +
                "ADVERTENCIA: Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            if (clienteService.eliminarCliente(seleccionado.getId())) {
                actualizarTabla();
                actualizarTiposCliente();
                mostrarInformacion("Éxito", "Cliente eliminado correctamente.");
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el cliente.");
            }
        }
    }

    /**
     * Ver el historial de compras del cliente seleccionado
     */
    private void verHistorialCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione un cliente para ver su historial.");
            return;
        }

        // Crear ventana de información del cliente
        Stage stageHistorial = new Stage();
        stageHistorial.initModality(Modality.APPLICATION_MODAL);
        stageHistorial.setTitle("Información del Cliente - " + seleccionado.getNombre());
        stageHistorial.setMinWidth(500);
        stageHistorial.setMinHeight(400);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Información del cliente
        VBox infoCliente = new VBox(10);
        infoCliente.setPadding(new Insets(15));
        infoCliente.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        Label titulo = new Label("Información del Cliente");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);

        grid.add(new Label("ID:"), 0, 0);
        grid.add(new Label(seleccionado.getId()), 1, 0);

        grid.add(new Label("Nombre:"), 0, 1);
        grid.add(new Label(seleccionado.getNombre()), 1, 1);

        grid.add(new Label("Contacto:"), 0, 2);
        grid.add(new Label(seleccionado.getContacto()), 1, 2);

        grid.add(new Label("Tipo:"), 0, 3);
        grid.add(new Label(seleccionado.getTipoCliente()), 1, 3);

        grid.add(new Label("Email:"), 0, 4);
        grid.add(new Label(seleccionado.getEmail()), 1, 4);

        grid.add(new Label("Dirección:"), 0, 5);
        grid.add(new Label(seleccionado.getDireccion()), 1, 5);

        grid.add(new Label("Total Compras:"), 0, 6);
        Label lblTotalCompras = new Label(String.format("$%.2f", seleccionado.getTotalCompras()));
        lblTotalCompras.setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        grid.add(lblTotalCompras, 1, 6);

        grid.add(new Label("Fecha Registro:"), 0, 7);
        grid.add(new Label(seleccionado.getFechaRegistro().toString()), 1, 7);

        // Es VIP?
        boolean esVIP = seleccionado.esClienteVIP(100000);
        grid.add(new Label("Estado:"), 0, 8);
        Label lblEstado = new Label(esVIP ? "Cliente VIP" : "Cliente Regular");
        lblEstado.setStyle(esVIP ? "-fx-font-weight: bold; -fx-text-fill: #f39c12;" : "-fx-text-fill: #7f8c8d;");
        grid.add(lblEstado, 1, 8);

        infoCliente.getChildren().addAll(titulo, grid);

        // Botón cerrar
        Button btnCerrarHistorial = new Button("Cerrar");
        btnCerrarHistorial.setOnAction(e -> stageHistorial.close());

        HBox botones = new HBox(btnCerrarHistorial);
        botones.setAlignment(Pos.CENTER);

        root.getChildren().addAll(infoCliente, botones);

        Scene scene = new Scene(root);
        stageHistorial.setScene(scene);
        stageHistorial.showAndWait();
    }

    /**
     * Filtra los clientes según los criterios
     */
    private void filtrarClientes() {
        String textoBusqueda = txtBuscar.getText().toLowerCase();
        String tipoSeleccionado = cbTipoCliente.getValue();

        listaClientes.clear();

        clienteService.obtenerTodosLosClientes().stream()
                .filter(c -> textoBusqueda.isEmpty() ||
                        c.getNombre().toLowerCase().contains(textoBusqueda))
                .filter(c -> tipoSeleccionado == null ||
                        tipoSeleccionado.equals("Todos") ||
                        c.getTipoCliente().equals(tipoSeleccionado))
                .forEach(listaClientes::add);
    }

    /**
     * Limpia todos los filtros
     */
    private void limpiarFiltros() {
        txtBuscar.clear();
        cbTipoCliente.setValue("Todos");
        actualizarTabla();
    }

    /**
     * Actualiza la tabla con todos los clientes
     */
    private void actualizarTabla() {
        listaClientes.clear();
        listaClientes.addAll(clienteService.obtenerTodosLosClientes());
    }

    /**
     * Actualiza el ComboBox de tipos de cliente
     */
    private void actualizarTiposCliente() {
        cbTipoCliente.getItems().clear();
        cbTipoCliente.getItems().add("Todos");
        cbTipoCliente.getItems().addAll(clienteService.obtenerTiposCliente());
        cbTipoCliente.setValue("Todos");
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
     * Muestra la ventana de clientes
     */
    public void mostrar() {
        actualizarTabla();
        actualizarTiposCliente();
        stage.show();
    }
}
