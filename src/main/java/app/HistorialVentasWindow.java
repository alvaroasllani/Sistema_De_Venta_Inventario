package app;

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
import service.VentaService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Ventana para mostrar el historial de ventas y estadísticas
 */
public class HistorialVentasWindow {

    private VentaService ventaService;
    private Stage stage;
    private TableView<Venta> tablaVentas;
    private ObservableList<Venta> listaVentas;
    private DatePicker dpFechaInicio;
    private DatePicker dpFechaFin;
    private Label lblTotalVentas;
    private Label lblTotalIngresos;
    private Label lblPromedioVenta;

    public HistorialVentasWindow(VentaService ventaService) {
        this.ventaService = ventaService;
        this.listaVentas = FXCollections.observableArrayList();
        inicializarVentana();
    }

    /**
     * Inicializa la ventana del historial
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Historial de Ventas");
        stage.setMinWidth(1000);
        stage.setMinHeight(700);

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        Label titulo = new Label("Historial de Ventas");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titulo.setStyle("-fx-text-fill: #2c3e50;");

        // Panel de filtros
        HBox panelFiltros = crearPanelFiltros();

        // Panel de estadísticas
        HBox panelEstadisticas = crearPanelEstadisticas();

        // Tabla de ventas
        tablaVentas = crearTablaVentas();

        // Panel de botones
        HBox panelBotones = crearPanelBotones();

        root.getChildren().addAll(titulo, panelFiltros, panelEstadisticas, tablaVentas, panelBotones);

        Scene scene = new Scene(root);
        stage.setScene(scene);

        // Cargar datos iniciales
        actualizarDatos();
    }

    /**
     * Crea el panel de filtros por fecha
     */
    private HBox crearPanelFiltros() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        Label lblFiltros = new Label("Filtrar por fecha:");
        lblFiltros.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label lblFechaInicio = new Label("Desde:");
        dpFechaInicio = new DatePicker();
        dpFechaInicio.setValue(LocalDate.now().minusMonths(1));

        Label lblFechaFin = new Label("Hasta:");
        dpFechaFin = new DatePicker();
        dpFechaFin.setValue(LocalDate.now());

        Button btnFiltrar = new Button("🔍 Filtrar");
        btnFiltrar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnFiltrar.setOnAction(e -> filtrarVentas());

        Button btnLimpiarFiltro = new Button("🗑️ Limpiar");
        btnLimpiarFiltro.setOnAction(e -> limpiarFiltros());

        Button btnHoy = new Button("📅 Hoy");
        btnHoy.setOnAction(e -> filtrarVentasHoy());

        Button btnMes = new Button("📊 Este Mes");
        btnMes.setOnAction(e -> filtrarVentasMes());

        panel.getChildren().addAll(lblFiltros, lblFechaInicio, dpFechaInicio,
                lblFechaFin, dpFechaFin, btnFiltrar, btnLimpiarFiltro, btnHoy, btnMes);

        return panel;
    }

    /**
     * Crea el panel de estadísticas
     */
    private HBox crearPanelEstadisticas() {
        HBox panel = new HBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Total de ventas
        VBox statVentas = crearCardEstadistica("Total Ventas", "0", "#3498db");
        lblTotalVentas = (Label) statVentas.getChildren().get(0);

        // Total ingresos
        VBox statIngresos = crearCardEstadistica("Total Ingresos", "$0.00", "#2ecc71");
        lblTotalIngresos = (Label) statIngresos.getChildren().get(0);

        // Promedio por venta
        VBox statPromedio = crearCardEstadistica("Promedio Venta", "$0.00", "#f39c12");
        lblPromedioVenta = (Label) statPromedio.getChildren().get(0);

        panel.getChildren().addAll(statVentas, statIngresos, statPromedio);

        return panel;
    }

    /**
     * Crea una tarjeta de estadística
     */
    private VBox crearCardEstadistica(String titulo, String valor, String color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5;");
        card.setMinWidth(150);

        Label labelValor = new Label(valor);
        labelValor.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        labelValor.setStyle("-fx-text-fill: " + color + ";");

        Label labelTitulo = new Label(titulo);
        labelTitulo.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        labelTitulo.setStyle("-fx-text-fill: #7f8c8d;");

        card.getChildren().addAll(labelValor, labelTitulo);

        return card;
    }

    /**
     * Crea la tabla de ventas
     */
    private TableView<Venta> crearTablaVentas() {
        TableView<Venta> tabla = new TableView<>();
        tabla.setPrefHeight(350);
        tabla.setItems(listaVentas);

        // Columna ID
        TableColumn<Venta, String> colId = new TableColumn<>("ID Venta");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);

        // Columna Cliente
        TableColumn<Venta, String> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(cellData -> {
            Cliente cliente = cellData.getValue().getCliente();
            return new SimpleStringProperty(cliente != null ? cliente.getNombre() : "Cliente General");
        });
        colCliente.setPrefWidth(150);

        // Columna Fecha
        TableColumn<Venta, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(cellData -> {
            LocalDate fecha = cellData.getValue().getFecha().toLocalDate();
            return new SimpleStringProperty(fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        });
        colFecha.setPrefWidth(100);

        // Columna Hora
        TableColumn<Venta, String> colHora = new TableColumn<>("Hora");
        colHora.setCellValueFactory(cellData -> {
            String hora = cellData.getValue().getFecha().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
            return new SimpleStringProperty(hora);
        });
        colHora.setPrefWidth(80);

        // Columna Items
        TableColumn<Venta, String> colItems = new TableColumn<>("Items");
        colItems.setCellValueFactory(
                cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getItems().size())));
        colItems.setPrefWidth(60);

        // Columna Cantidad
        TableColumn<Venta, String> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(
                cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getCantidadTotalItems())));
        colCantidad.setPrefWidth(80);

        // Columna Método de Pago
        TableColumn<Venta, String> colMetodoPago = new TableColumn<>("Método Pago");
        colMetodoPago.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));
        colMetodoPago.setPrefWidth(120);

        // Columna Total
        TableColumn<Venta, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(100);
        colTotal.setCellFactory(col -> new TableCell<Venta, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", total));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71;");
                }
            }
        });

        // Columna Estado
        TableColumn<Venta, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEstado.setPrefWidth(100);
        colEstado.setCellFactory(col -> new TableCell<Venta, String>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                if (empty || estado == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(estado);
                    if ("Completada".equals(estado)) {
                        setStyle("-fx-background-color: #d5f4e6; -fx-text-fill: #27ae60;");
                    } else if ("Cancelada".equals(estado)) {
                        setStyle("-fx-background-color: #fadbd8; -fx-text-fill: #e74c3c;");
                    }
                }
            }
        });

        tabla.getColumns().addAll(colId, colCliente, colFecha, colHora, colItems,
                colCantidad, colMetodoPago, colTotal, colEstado);

        // Doble clic para ver detalles
        tabla.setRowFactory(tv -> {
            TableRow<Venta> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    mostrarDetallesVenta(row.getItem());
                }
            });
            return row;
        });

        return tabla;
    }

    /**
     * Crea el panel de botones
     */
    private HBox crearPanelBotones() {
        HBox panel = new HBox(10);
        panel.setAlignment(Pos.CENTER);

        Button btnDetalles = new Button("👁️ Ver Detalles");
        btnDetalles.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnDetalles.setOnAction(e -> verDetallesVentaSeleccionada());

        Button btnActualizar = new Button("🔄 Actualizar");
        btnActualizar.setOnAction(e -> actualizarDatos());

        Button btnExportar = new Button("📊 Exportar");
        btnExportar.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        btnExportar.setOnAction(e -> exportarDatos());

        Button btnCerrar = new Button("❌ Cerrar");
        btnCerrar.setOnAction(e -> stage.close());

        panel.getChildren().addAll(btnDetalles, btnActualizar, btnExportar, btnCerrar);

        return panel;
    }

    /**
     * Filtra las ventas por el rango de fechas seleccionado
     */
    private void filtrarVentas() {
        LocalDate fechaInicio = dpFechaInicio.getValue();
        LocalDate fechaFin = dpFechaFin.getValue();

        if (fechaInicio == null || fechaFin == null) {
            mostrarAlerta("Fechas requeridas", "Por favor seleccione las fechas de inicio y fin.");
            return;
        }

        if (fechaInicio.isAfter(fechaFin)) {
            mostrarAlerta("Fechas inválidas", "La fecha de inicio debe ser anterior a la fecha de fin.");
            return;
        }

        List<Venta> ventasFiltradas = ventaService.obtenerVentasEntreFechas(fechaInicio, fechaFin);
        listaVentas.setAll(ventasFiltradas);
        actualizarEstadisticas();
    }

    /**
     * Filtra las ventas del día actual
     */
    private void filtrarVentasHoy() {
        LocalDate hoy = LocalDate.now();
        dpFechaInicio.setValue(hoy);
        dpFechaFin.setValue(hoy);
        filtrarVentas();
    }

    /**
     * Filtra las ventas del mes actual
     */
    private void filtrarVentasMes() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        dpFechaInicio.setValue(inicioMes);
        dpFechaFin.setValue(hoy);
        filtrarVentas();
    }

    /**
     * Limpia los filtros y muestra todas las ventas
     */
    private void limpiarFiltros() {
        dpFechaInicio.setValue(null);
        dpFechaFin.setValue(null);
        actualizarDatos();
    }

    /**
     * Actualiza todos los datos de la ventana
     */
    private void actualizarDatos() {
        listaVentas.setAll(ventaService.obtenerTodasLasVentas());
        actualizarEstadisticas();
    }

    /**
     * Actualiza las estadísticas mostradas
     */
    private void actualizarEstadisticas() {
        List<Venta> ventasActuales = listaVentas.stream()
                .filter(v -> !"Cancelada".equals(v.getEstado()))
                .toList();

        int totalVentas = ventasActuales.size();
        double totalIngresos = ventasActuales.stream().mapToDouble(Venta::getTotal).sum();
        double promedioVenta = totalVentas > 0 ? totalIngresos / totalVentas : 0;

        lblTotalVentas.setText(String.valueOf(totalVentas));
        lblTotalIngresos.setText(String.format("$%.2f", totalIngresos));
        lblPromedioVenta.setText(String.format("$%.2f", promedioVenta));
    }

    /**
     * Ver detalles de la venta seleccionada
     */
    private void verDetallesVentaSeleccionada() {
        Venta ventaSeleccionada = tablaVentas.getSelectionModel().getSelectedItem();
        if (ventaSeleccionada == null) {
            mostrarAlerta("Selección requerida", "Por favor seleccione una venta para ver los detalles.");
            return;
        }

        mostrarDetallesVenta(ventaSeleccionada);
    }

    /**
     * Muestra los detalles de una venta en una ventana modal
     */
    private void mostrarDetallesVenta(Venta venta) {
        DetalleVentaWindow detalleWindow = new DetalleVentaWindow(venta);
        detalleWindow.mostrar();
    }

    /**
     * Exporta los datos a un formato de texto
     */
    private void exportarDatos() {
        StringBuilder reporte = new StringBuilder();
        reporte.append("=== REPORTE DE VENTAS ===\\n");
        reporte.append("Fecha de generación: ")
                .append(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\\n\\n");

        // Estadísticas generales
        reporte.append("ESTADÍSTICAS GENERALES:\\n");
        reporte.append("Total de ventas: ").append(lblTotalVentas.getText()).append("\\n");
        reporte.append("Total de ingresos: ").append(lblTotalIngresos.getText()).append("\\n");
        reporte.append("Promedio por venta: ").append(lblPromedioVenta.getText()).append("\\n\\n");

        // Detalle de ventas
        reporte.append("DETALLE DE VENTAS:\\n");
        reporte.append(String.format("%-10s %-15s %-12s %-8s %-6s %-10s %-15s %-10s\\n",
                "ID", "Cliente", "Fecha", "Hora", "Items", "Cantidad", "Método Pago", "Total"));
        reporte.append("-".repeat(100)).append("\\n");

        for (Venta venta : listaVentas) {
            String cliente = venta.getCliente() != null ? venta.getCliente().getNombre() : "General";
            String fecha = venta.getFecha().toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String hora = venta.getFecha().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));

            reporte.append(String.format("%-10s %-15s %-12s %-8s %-6d %-10d %-15s $%-9.2f\\n",
                    venta.getId(),
                    cliente.length() > 15 ? cliente.substring(0, 12) + "..." : cliente,
                    fecha,
                    hora,
                    venta.getItems().size(),
                    venta.getCantidadTotalItems(),
                    venta.getMetodoPago(),
                    venta.getTotal()));
        }

        // Mostrar reporte en ventana
        TextArea areaReporte = new TextArea(reporte.toString());
        areaReporte.setEditable(false);
        areaReporte.setFont(Font.font("Courier New", 12));

        Stage stageReporte = new Stage();
        stageReporte.setTitle("Reporte de Ventas");
        stageReporte.setScene(new Scene(new VBox(areaReporte), 800, 600));
        stageReporte.show();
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
     * Muestra la ventana del historial
     */
    public void mostrar() {
        actualizarDatos();
        stage.show();
    }
}
