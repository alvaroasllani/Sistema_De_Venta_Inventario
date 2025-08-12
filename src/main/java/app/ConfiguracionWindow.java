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

import model.Negocio;

/**
 * Ventana para configurar los datos del negocio
 */
public class ConfiguracionWindow {

    private Stage stage;
    private Negocio negocio;
    private boolean guardado = false;

    // Campos del formulario
    private TextField txtNombre;
    private ComboBox<String> cbTipo;
    private TextField txtPropietario;
    private TextField txtDireccion;
    private TextField txtTelefono;
    private TextField txtEmail;
    private TextField txtNit;
    private ComboBox<String> cbMoneda;
    private TextField txtMontoVIP;

    public ConfiguracionWindow(Negocio negocio) {
        this.negocio = negocio;
        inicializarVentana();
    }

    /**
     * Inicializa la ventana de configuración
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Configuración del Negocio");
        stage.setResizable(false);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        Label titulo = new Label("Configuración del Negocio");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titulo.setStyle("-fx-text-fill: #2c3e50;");
        titulo.setAlignment(Pos.CENTER);
        titulo.setMaxWidth(Double.MAX_VALUE);

        // Formulario
        ScrollPane scrollPane = new ScrollPane(crearFormulario());
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);
        scrollPane.setStyle("-fx-background: transparent;");

        // Botones
        HBox botones = crearBotones();

        root.getChildren().addAll(titulo, scrollPane, botones);

        Scene scene = new Scene(root, 500, 600);
        stage.setScene(scene);

        // Cargar datos actuales
        cargarDatos();
    }

    /**
     * Crea el formulario de configuración
     */
    private VBox crearFormulario() {
        VBox formulario = new VBox(15);
        formulario.setPadding(new Insets(20));
        formulario.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Sección: Información Básica
        Label lblSeccionBasica = new Label("📋 Información Básica");
        lblSeccionBasica.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblSeccionBasica.setStyle("-fx-text-fill: #34495e;");

        // Nombre del negocio
        Label lblNombre = new Label("Nombre del Negocio *");
        lblNombre.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtNombre = new TextField();
        txtNombre.setPromptText("Nombre de su negocio");

        // Tipo de negocio
        Label lblTipo = new Label("Tipo de Negocio *");
        lblTipo.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll(
                "Tienda General", "Restaurante", "Ferretería", "Farmacia",
                "Supermercado", "Gimnasio", "Librería", "Tecnología",
                "Ropa y Accesorios", "Servicios", "Otro");
        cbTipo.setMaxWidth(Double.MAX_VALUE);

        // Propietario
        Label lblPropietario = new Label("Propietario/Gerente");
        lblPropietario.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtPropietario = new TextField();
        txtPropietario.setPromptText("Nombre del propietario o gerente");

        // Separador
        Separator sep1 = new Separator();

        // Sección: Información de Contacto
        Label lblSeccionContacto = new Label("📞 Información de Contacto");
        lblSeccionContacto.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblSeccionContacto.setStyle("-fx-text-fill: #34495e;");

        // Dirección
        Label lblDireccion = new Label("Dirección");
        lblDireccion.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtDireccion = new TextField();
        txtDireccion.setPromptText("Dirección completa del negocio");

        // Teléfono
        Label lblTelefono = new Label("Teléfono");
        lblTelefono.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtTelefono = new TextField();
        txtTelefono.setPromptText("Número de teléfono");

        // Email
        Label lblEmail = new Label("Email");
        lblEmail.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtEmail = new TextField();
        txtEmail.setPromptText("correo@negocio.com");

        // NIT
        Label lblNit = new Label("NIT/RUC");
        lblNit.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtNit = new TextField();
        txtNit.setPromptText("Número de identificación tributaria");

        // Separador
        Separator sep2 = new Separator();

        // Sección: Configuración del Sistema
        Label lblSeccionSistema = new Label("⚙️ Configuración del Sistema");
        lblSeccionSistema.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblSeccionSistema.setStyle("-fx-text-fill: #34495e;");

        // Moneda
        Label lblMoneda = new Label("Moneda");
        lblMoneda.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        cbMoneda = new ComboBox<>();
        cbMoneda.getItems().addAll("COP", "USD", "EUR", "MXN", "ARS", "CLP", "PEN");
        cbMoneda.setMaxWidth(Double.MAX_VALUE);

        // Monto VIP
        Label lblMontoVIP = new Label("Monto mínimo para Cliente VIP");
        lblMontoVIP.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtMontoVIP = new TextField();
        txtMontoVIP.setPromptText("1000000");

        // Información adicional
        VBox infoAdicional = new VBox(5);
        infoAdicional.setStyle("-fx-background-color: #e8f4fd; -fx-padding: 10; -fx-background-radius: 5;");

        Label lblInfoTitulo = new Label("ℹ️ Información del Sistema");
        lblInfoTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        lblInfoTitulo.setStyle("-fx-text-fill: #2980b9;");

        Label lblFechaCreacion = new Label("Fecha de creación: " + negocio.getFechaCreacion());
        lblFechaCreacion.setStyle("-fx-text-fill: #34495e;");

        Label lblVersion = new Label("Versión del sistema: 1.0");
        lblVersion.setStyle("-fx-text-fill: #34495e;");

        infoAdicional.getChildren().addAll(lblInfoTitulo, lblFechaCreacion, lblVersion);

        // Nota sobre campos obligatorios
        Label nota = new Label("* Campos obligatorios");
        nota.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 10px;");

        formulario.getChildren().addAll(
                lblSeccionBasica,
                lblNombre, txtNombre,
                lblTipo, cbTipo,
                lblPropietario, txtPropietario,
                sep1,
                lblSeccionContacto,
                lblDireccion, txtDireccion,
                lblTelefono, txtTelefono,
                lblEmail, txtEmail,
                lblNit, txtNit,
                sep2,
                lblSeccionSistema,
                lblMoneda, cbMoneda,
                lblMontoVIP, txtMontoVIP,
                infoAdicional,
                nota);

        return formulario;
    }

    /**
     * Crea los botones del formulario
     */
    private HBox crearBotones() {
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);

        Button btnGuardar = new Button("💾 Guardar Configuración");
        btnGuardar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnGuardar.setPrefWidth(150);
        btnGuardar.setOnAction(e -> guardarConfiguracion());

        Button btnRestablecer = new Button("🔄 Restablecer");
        btnRestablecer.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRestablecer.setPrefWidth(120);
        btnRestablecer.setOnAction(e -> cargarDatos());

        Button btnCancelar = new Button("❌ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancelar.setPrefWidth(100);
        btnCancelar.setOnAction(e -> stage.close());

        botones.getChildren().addAll(btnGuardar, btnRestablecer, btnCancelar);

        return botones;
    }

    /**
     * Carga los datos actuales del negocio en el formulario
     */
    private void cargarDatos() {
        txtNombre.setText(negocio.getNombre());
        cbTipo.setValue(negocio.getTipo());
        txtPropietario.setText(negocio.getPropietario());
        txtDireccion.setText(negocio.getDireccion());
        txtTelefono.setText(negocio.getTelefono());
        txtEmail.setText(negocio.getEmail());
        txtNit.setText(negocio.getNit());
        cbMoneda.setValue(negocio.getMoneda());
        txtMontoVIP.setText(String.valueOf(negocio.getMontoVIP()));
    }

    /**
     * Guarda la configuración después de validar los datos
     */
    private void guardarConfiguracion() {
        if (!validarDatos()) {
            return;
        }

        try {
            // Actualizar datos del negocio
            negocio.setNombre(txtNombre.getText().trim());
            negocio.setTipo(cbTipo.getValue());
            negocio.setPropietario(txtPropietario.getText().trim());
            negocio.setDireccion(txtDireccion.getText().trim());
            negocio.setTelefono(txtTelefono.getText().trim());
            negocio.setEmail(txtEmail.getText().trim());
            negocio.setNit(txtNit.getText().trim());
            negocio.setMoneda(cbMoneda.getValue());
            negocio.setMontoVIP(Double.parseDouble(txtMontoVIP.getText().trim()));

            guardado = true;
            mostrarInformacion("Configuración Guardada",
                    "La configuración del negocio se ha guardado correctamente.");
            stage.close();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "El monto VIP debe ser un número válido.");
        } catch (Exception e) {
            mostrarAlerta("Error inesperado", "Ocurrió un error al guardar la configuración: " + e.getMessage());
        }
    }

    /**
     * Valida los datos del formulario
     * 
     * @return true si todos los datos son válidos
     */
    private boolean validarDatos() {
        StringBuilder errores = new StringBuilder();

        // Validar nombre
        if (txtNombre.getText().trim().isEmpty()) {
            errores.append("- El nombre del negocio es obligatorio\\n");
        }

        // Validar tipo
        if (cbTipo.getValue() == null) {
            errores.append("- Debe seleccionar un tipo de negocio\\n");
        }

        // Validar email si se proporciona
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !esEmailValido(email)) {
            errores.append("- El formato del email no es válido\\n");
        }

        // Validar monto VIP
        try {
            double montoVIP = Double.parseDouble(txtMontoVIP.getText().trim());
            if (montoVIP < 0) {
                errores.append("- El monto VIP no puede ser negativo\\n");
            }
        } catch (NumberFormatException e) {
            errores.append("- El monto VIP debe ser un número válido\\n");
        }

        // Validar moneda
        if (cbMoneda.getValue() == null) {
            errores.append("- Debe seleccionar una moneda\\n");
        }

        if (errores.length() > 0) {
            mostrarAlerta("Errores de validación", errores.toString());
            return false;
        }

        return true;
    }

    /**
     * Valida el formato de un email
     * 
     * @param email email a validar
     * @return true si el formato es válido
     */
    private boolean esEmailValido(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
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
     * Muestra la ventana de configuración
     * 
     * @return true si se guardó la configuración, false si se canceló
     */
    public boolean mostrar() {
        stage.showAndWait();
        return guardado;
    }
}
