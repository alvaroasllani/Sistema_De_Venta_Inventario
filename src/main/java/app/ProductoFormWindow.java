package app;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import model.Producto;
import service.Inventario;

/**
 * Ventana de formulario para agregar o editar productos
 */
public class ProductoFormWindow {

    private Stage stage;
    private Producto producto;
    private Inventario inventario;
    private boolean esNuevo;
    private boolean guardado = false;

    // Campos del formulario
    private TextField txtId;
    private TextField txtNombre;
    private TextField txtPrecio;
    private TextField txtStock;
    private TextField txtCategoria;
    private TextArea txtDescripcion;

    public ProductoFormWindow(Producto producto, Inventario inventario) {
        this.producto = producto;
        this.inventario = inventario;
        this.esNuevo = (producto == null);

        if (esNuevo) {
            this.producto = new Producto();
        }

        inicializarVentana();
    }

    /**
     * Inicializa la ventana del formulario
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(esNuevo ? "Agregar Producto" : "Editar Producto");
        stage.setResizable(false);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        Label titulo = new Label(esNuevo ? "Agregar Nuevo Producto" : "Editar Producto");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titulo.setStyle("-fx-text-fill: #2c3e50;");
        titulo.setAlignment(Pos.CENTER);
        titulo.setMaxWidth(Double.MAX_VALUE);

        // Formulario
        VBox formulario = crearFormulario();

        // Botones
        HBox botones = crearBotones();

        root.getChildren().addAll(titulo, formulario, botones);

        Scene scene = new Scene(root, 400, 500);
        stage.setScene(scene);

        // Cargar datos si es edición
        if (!esNuevo) {
            cargarDatosProducto();
        }
    }

    /**
     * Crea el formulario de entrada de datos
     */
    private VBox crearFormulario() {
        VBox formulario = new VBox(10);
        formulario.setPadding(new Insets(20));
        formulario.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Campo ID
        Label lblId = new Label("ID del Producto *");
        lblId.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtId = new TextField();
        txtId.setPromptText("Ej: P001");
        txtId.setDisable(!esNuevo); // Solo editable para productos nuevos

        // Campo Nombre
        Label lblNombre = new Label("Nombre *");
        lblNombre.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtNombre = new TextField();
        txtNombre.setPromptText("Nombre del producto");

        // Campo Precio
        Label lblPrecio = new Label("Precio *");
        lblPrecio.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtPrecio = new TextField();
        txtPrecio.setPromptText("0.00");

        // Campo Stock
        Label lblStock = new Label("Cantidad en Stock *");
        lblStock.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtStock = new TextField();
        txtStock.setPromptText("0");

        // Campo Categoría
        Label lblCategoria = new Label("Categoría *");
        lblCategoria.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtCategoria = new TextField();
        txtCategoria.setPromptText("Ej: Tecnología, Papelería, etc.");

        // Campo Descripción
        Label lblDescripcion = new Label("Descripción");
        lblDescripcion.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtDescripcion = new TextArea();
        txtDescripcion.setPromptText("Descripción opcional del producto");
        txtDescripcion.setPrefRowCount(3);
        txtDescripcion.setWrapText(true);

        // Nota sobre campos obligatorios
        Label nota = new Label("* Campos obligatorios");
        nota.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 10px;");

        formulario.getChildren().addAll(
                lblId, txtId,
                lblNombre, txtNombre,
                lblPrecio, txtPrecio,
                lblStock, txtStock,
                lblCategoria, txtCategoria,
                lblDescripcion, txtDescripcion,
                nota);

        return formulario;
    }

    /**
     * Crea los botones del formulario
     */
    private HBox crearBotones() {
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);

        Button btnGuardar = new Button(esNuevo ? "➕ Agregar" : "💾 Guardar");
        btnGuardar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnGuardar.setPrefWidth(100);
        btnGuardar.setOnAction(e -> guardarProducto());

        Button btnCancelar = new Button("❌ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancelar.setPrefWidth(100);
        btnCancelar.setOnAction(e -> stage.close());

        botones.getChildren().addAll(btnGuardar, btnCancelar);

        return botones;
    }

    /**
     * Carga los datos del producto en el formulario (para edición)
     */
    private void cargarDatosProducto() {
        txtId.setText(producto.getId());
        txtNombre.setText(producto.getNombre());
        txtPrecio.setText(String.valueOf(producto.getPrecio()));
        txtStock.setText(String.valueOf(producto.getCantidadEnStock()));
        txtCategoria.setText(producto.getCategoria());
        txtDescripcion.setText(producto.getDescripcion());
    }

    /**
     * Guarda el producto después de validar los datos
     */
    private void guardarProducto() {
        if (!validarDatos()) {
            return;
        }

        try {
            // Actualizar datos del producto
            producto.setId(txtId.getText().trim());
            producto.setNombre(txtNombre.getText().trim());
            producto.setPrecio(Double.parseDouble(txtPrecio.getText().trim()));
            producto.setCantidadEnStock(Integer.parseInt(txtStock.getText().trim()));
            producto.setCategoria(txtCategoria.getText().trim());
            producto.setDescripcion(txtDescripcion.getText().trim());

            // Guardar en inventario
            boolean exito;
            if (esNuevo) {
                exito = inventario.agregarProducto(producto);
                if (!exito) {
                    mostrarAlerta("Error", "Ya existe un producto con el ID especificado.");
                    return;
                }
            } else {
                exito = inventario.actualizarProducto(producto);
            }

            if (exito) {
                guardado = true;
                mostrarInformacion("Éxito",
                        esNuevo ? "Producto agregado correctamente." : "Producto actualizado correctamente.");
                stage.close();
            } else {
                mostrarAlerta("Error", "No se pudo guardar el producto.");
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Verifique que el precio y stock sean números válidos.");
        }
    }

    /**
     * Valida los datos del formulario
     * 
     * @return true si todos los datos son válidos
     */
    private boolean validarDatos() {
        StringBuilder errores = new StringBuilder();

        // Validar ID
        if (txtId.getText().trim().isEmpty()) {
            errores.append("- El ID es obligatorio\\n");
        }

        // Validar nombre
        if (txtNombre.getText().trim().isEmpty()) {
            errores.append("- El nombre es obligatorio\\n");
        }

        // Validar precio
        try {
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            if (precio < 0) {
                errores.append("- El precio no puede ser negativo\\n");
            }
        } catch (NumberFormatException e) {
            errores.append("- El precio debe ser un número válido\\n");
        }

        // Validar stock
        try {
            int stock = Integer.parseInt(txtStock.getText().trim());
            if (stock < 0) {
                errores.append("- El stock no puede ser negativo\\n");
            }
        } catch (NumberFormatException e) {
            errores.append("- El stock debe ser un número entero válido\\n");
        }

        // Validar categoría
        if (txtCategoria.getText().trim().isEmpty()) {
            errores.append("- La categoría es obligatoria\\n");
        }

        if (errores.length() > 0) {
            mostrarAlerta("Errores de validación", errores.toString());
            return false;
        }

        return true;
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
     * Muestra la ventana del formulario
     * 
     * @return true si se guardó el producto, false si se canceló
     */
    public boolean mostrar() {
        stage.showAndWait();
        return guardado;
    }
}
