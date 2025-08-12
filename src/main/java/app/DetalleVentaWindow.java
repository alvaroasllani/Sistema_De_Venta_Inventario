package app;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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

import java.time.format.DateTimeFormatter;

/**
 * Ventana para mostrar los detalles de una venta específica
 */
public class DetalleVentaWindow {

    private Venta venta;
    private Stage stage;

    public DetalleVentaWindow(Venta venta) {
        this.venta = venta;
        inicializarVentana();
    }

    /**
     * Inicializa la ventana de detalles
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Detalles de Venta - " + venta.getId());
        stage.setMinWidth(700);
        stage.setMinHeight(500);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        Label titulo = new Label("Detalles de la Venta");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titulo.setStyle("-fx-text-fill: #2c3e50;");
        titulo.setAlignment(Pos.CENTER);
        titulo.setMaxWidth(Double.MAX_VALUE);

        // Información general de la venta
        VBox infoGeneral = crearInfoGeneral();

        // Tabla de items
        TableView<ItemVenta> tablaItems = crearTablaItems();

        // Panel de totales
        HBox panelTotales = crearPanelTotales();

        // Botones
        HBox botones = crearBotones();

        root.getChildren().addAll(titulo, infoGeneral, tablaItems, panelTotales, botones);

        Scene scene = new Scene(root);
        stage.setScene(scene);
    }

    /**
     * Crea el panel con la información general de la venta
     */
    private VBox crearInfoGeneral() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        Label lblTitulo = new Label("Información General");
        lblTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblTitulo.setStyle("-fx-text-fill: #34495e;");

        // Grid para organizar la información
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 0, 0, 0));

        // Columna 1
        grid.add(crearCampoInfo("ID Venta:", venta.getId()), 0, 0);
        grid.add(crearCampoInfo("Cliente:",
                venta.getCliente() != null ? venta.getCliente().getNombre() : "Cliente General"), 0, 1);
        grid.add(crearCampoInfo("Fecha:",
                venta.getFecha().toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))), 0, 2);

        // Columna 2
        grid.add(crearCampoInfo("Hora:",
                venta.getFecha().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))), 1, 0);
        grid.add(crearCampoInfo("Método de Pago:", venta.getMetodoPago()), 1, 1);
        grid.add(crearCampoInfo("Estado:", venta.getEstado()), 1, 2);

        // Información del cliente si existe
        if (venta.getCliente() != null && !"C0000".equals(venta.getCliente().getId())) {
            Cliente cliente = venta.getCliente();
            grid.add(crearCampoInfo("Contacto Cliente:", cliente.getContacto()), 0, 3);
            grid.add(crearCampoInfo("Tipo Cliente:", cliente.getTipoCliente()), 1, 3);
        }

        // Observaciones si existen
        if (venta.getObservaciones() != null && !venta.getObservaciones().trim().isEmpty()) {
            VBox observaciones = new VBox(5);
            Label lblObs = new Label("Observaciones:");
            lblObs.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            TextArea txtObs = new TextArea(venta.getObservaciones());
            txtObs.setEditable(false);
            txtObs.setPrefRowCount(2);
            txtObs.setWrapText(true);
            observaciones.getChildren().addAll(lblObs, txtObs);

            panel.getChildren().add(observaciones);
        }

        panel.getChildren().addAll(lblTitulo, grid);

        return panel;
    }

    /**
     * Crea un campo de información con etiqueta y valor
     */
    private VBox crearCampoInfo(String etiqueta, String valor) {
        VBox campo = new VBox(2);

        Label lblEtiqueta = new Label(etiqueta);
        lblEtiqueta.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        lblEtiqueta.setStyle("-fx-text-fill: #7f8c8d;");

        Label lblValor = new Label(valor);
        lblValor.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        lblValor.setStyle("-fx-text-fill: #2c3e50;");

        campo.getChildren().addAll(lblEtiqueta, lblValor);

        return campo;
    }

    /**
     * Crea la tabla de items de la venta
     */
    private TableView<ItemVenta> crearTablaItems() {
        TableView<ItemVenta> tabla = new TableView<>();
        tabla.setPrefHeight(250);
        tabla.setItems(FXCollections.observableArrayList(venta.getItems()));

        // Columna Producto
        TableColumn<ItemVenta, String> colProducto = new TableColumn<>("Producto");
        colProducto.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getProducto().getNombre()));
        colProducto.setPrefWidth(200);

        // Columna Categoría
        TableColumn<ItemVenta, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(
                cellData -> new SimpleStringProperty(cellData.getValue().getProducto().getCategoria()));
        colCategoria.setPrefWidth(120);

        // Columna Cantidad
        TableColumn<ItemVenta, Integer> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colCantidad.setPrefWidth(80);
        colCantidad.setCellFactory(col -> new TableCell<ItemVenta, Integer>() {
            @Override
            protected void updateItem(Integer cantidad, boolean empty) {
                super.updateItem(cantidad, empty);
                if (!empty && cantidad != null) {
                    setText(cantidad.toString());
                    setAlignment(Pos.CENTER);
                } else {
                    setText(null);
                }
            }
        });

        // Columna Precio Unitario
        TableColumn<ItemVenta, Double> colPrecioUnit = new TableColumn<>("Precio Unit.");
        colPrecioUnit.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colPrecioUnit.setPrefWidth(100);
        colPrecioUnit.setCellFactory(col -> new TableCell<ItemVenta, Double>() {
            @Override
            protected void updateItem(Double precio, boolean empty) {
                super.updateItem(precio, empty);
                if (!empty && precio != null) {
                    setText(String.format("$%.2f", precio));
                    setAlignment(Pos.CENTER_RIGHT);
                } else {
                    setText(null);
                }
            }
        });

        // Columna Subtotal
        TableColumn<ItemVenta, Double> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setPrefWidth(100);
        colSubtotal.setCellFactory(col -> new TableCell<ItemVenta, Double>() {
            @Override
            protected void updateItem(Double subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                if (!empty && subtotal != null) {
                    setText(String.format("$%.2f", subtotal));
                    setAlignment(Pos.CENTER_RIGHT);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71;");
                } else {
                    setText(null);
                }
            }
        });

        tabla.getColumns().addAll(colProducto, colCategoria, colCantidad, colPrecioUnit, colSubtotal);

        // Título de la tabla
        Label tituloTabla = new Label("Items de la Venta");
        tituloTabla.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        tituloTabla.setStyle("-fx-text-fill: #34495e;");

        VBox contenedorTabla = new VBox(5);
        contenedorTabla.getChildren().addAll(tituloTabla, tabla);

        return tabla;
    }

    /**
     * Crea el panel de totales
     */
    private HBox crearPanelTotales() {
        HBox panel = new HBox(20);
        panel.setAlignment(Pos.CENTER_RIGHT);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Estadísticas de la venta
        VBox estadisticas = new VBox(5);
        estadisticas.setAlignment(Pos.CENTER_RIGHT);

        Label lblTotalItems = new Label("Total de Items: " + venta.getItems().size());
        lblTotalItems.setFont(Font.font("Arial", FontWeight.NORMAL, 14));

        Label lblCantidadTotal = new Label("Cantidad Total: " + venta.getCantidadTotalItems());
        lblCantidadTotal.setFont(Font.font("Arial", FontWeight.NORMAL, 14));

        estadisticas.getChildren().addAll(lblTotalItems, lblCantidadTotal);

        // Total de la venta
        VBox totalVenta = new VBox(5);
        totalVenta.setAlignment(Pos.CENTER_RIGHT);

        Label lblTotalTexto = new Label("TOTAL DE LA VENTA:");
        lblTotalTexto.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblTotalTexto.setStyle("-fx-text-fill: #34495e;");

        Label lblTotal = new Label(String.format("$%.2f", venta.getTotal()));
        lblTotal.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        lblTotal.setStyle("-fx-text-fill: #2ecc71;");

        totalVenta.getChildren().addAll(lblTotalTexto, lblTotal);

        panel.getChildren().addAll(estadisticas, new Separator(), totalVenta);

        return panel;
    }

    /**
     * Crea el panel de botones
     */
    private HBox crearBotones() {
        HBox panel = new HBox(10);
        panel.setAlignment(Pos.CENTER);

        Button btnImprimir = new Button("🖨️ Imprimir");
        btnImprimir.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnImprimir.setPrefWidth(120);
        btnImprimir.setOnAction(e -> imprimirVenta());

        Button btnExportar = new Button("📄 Exportar");
        btnExportar.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        btnExportar.setPrefWidth(120);
        btnExportar.setOnAction(e -> exportarVenta());

        Button btnCerrar = new Button("❌ Cerrar");
        btnCerrar.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCerrar.setPrefWidth(120);
        btnCerrar.setOnAction(e -> stage.close());

        panel.getChildren().addAll(btnImprimir, btnExportar, btnCerrar);

        return panel;
    }

    /**
     * Simula la impresión de la venta
     */
    private void imprimirVenta() {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Imprimir Venta");
        info.setHeaderText("Funcionalidad de Impresión");
        info.setContentText("En una implementación real, aquí se enviaría la venta a la impresora.\\n\\n" +
                "Venta: " + venta.getId() + "\\n" +
                "Total: $" + String.format("%.2f", venta.getTotal()));
        info.showAndWait();
    }

    /**
     * Exporta los detalles de la venta
     */
    private void exportarVenta() {
        StringBuilder factura = new StringBuilder();

        // Encabezado
        factura.append("=== FACTURA DE VENTA ===\\n");
        factura.append("ID Venta: ").append(venta.getId()).append("\\n");
        factura.append("Fecha: ")
                .append(venta.getFecha().toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\\n");
        factura.append("Hora: ").append(venta.getFecha().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .append("\\n");

        if (venta.getCliente() != null) {
            factura.append("Cliente: ").append(venta.getCliente().getNombre()).append("\\n");
            if (!venta.getCliente().getContacto().isEmpty()) {
                factura.append("Contacto: ").append(venta.getCliente().getContacto()).append("\\n");
            }
        }

        factura.append("Método de Pago: ").append(venta.getMetodoPago()).append("\\n");
        factura.append("Estado: ").append(venta.getEstado()).append("\\n\\n");

        // Detalle de items
        factura.append("DETALLE DE PRODUCTOS:\\n");
        factura.append("-".repeat(70)).append("\\n");
        factura.append(String.format("%-25s %8s %12s %12s\\n", "Producto", "Cant.", "Precio Unit.", "Subtotal"));
        factura.append("-".repeat(70)).append("\\n");

        for (ItemVenta item : venta.getItems()) {
            String nombreProducto = item.getProducto().getNombre();
            if (nombreProducto.length() > 25) {
                nombreProducto = nombreProducto.substring(0, 22) + "...";
            }

            factura.append(String.format("%-25s %8d $%11.2f $%11.2f\\n",
                    nombreProducto,
                    item.getCantidad(),
                    item.getPrecioUnitario(),
                    item.getSubtotal()));
        }

        factura.append("-".repeat(70)).append("\\n");
        factura.append(String.format("%46s $%11.2f\\n", "TOTAL:", venta.getTotal()));
        factura.append("\\n");

        // Información adicional
        factura.append("Total de Items: ").append(venta.getItems().size()).append("\\n");
        factura.append("Cantidad Total: ").append(venta.getCantidadTotalItems()).append("\\n");

        if (venta.getObservaciones() != null && !venta.getObservaciones().trim().isEmpty()) {
            factura.append("\\nObservaciones: ").append(venta.getObservaciones()).append("\\n");
        }

        factura.append("\\n¡Gracias por su compra!");

        // Mostrar en ventana
        TextArea areaFactura = new TextArea(factura.toString());
        areaFactura.setEditable(false);
        areaFactura.setFont(Font.font("Courier New", 12));

        Stage stageFactura = new Stage();
        stageFactura.setTitle("Factura - " + venta.getId());
        stageFactura.setScene(new Scene(new VBox(areaFactura), 600, 500));
        stageFactura.show();
    }

    /**
     * Muestra la ventana de detalles
     */
    public void mostrar() {
        stage.showAndWait();
    }
}
