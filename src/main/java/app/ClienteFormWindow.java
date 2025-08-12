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

import model.Cliente;
import service.ClienteService;

/**
 * Ventana de formulario para agregar o editar clientes
 */
public class ClienteFormWindow {

    private Stage stage;
    private Cliente cliente;
    private ClienteService clienteService;
    private boolean esNuevo;
    private boolean guardado = false;

    // Campos del formulario
    private TextField txtNombre;
    private TextField txtContacto;
    private ComboBox<String> cbTipoCliente;
    private TextField txtEmail;
    private TextArea txtDireccion;

    public ClienteFormWindow(Cliente cliente, ClienteService clienteService) {
        this.cliente = cliente;
        this.clienteService = clienteService;
        this.esNuevo = (cliente == null);

        if (esNuevo) {
            this.cliente = new Cliente();
        }

        inicializarVentana();
    }

    /**
     * Inicializa la ventana del formulario
     */
    private void inicializarVentana() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(esNuevo ? "Agregar Cliente" : "Editar Cliente");
        stage.setResizable(false);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Título
        Label titulo = new Label(esNuevo ? "Agregar Nuevo Cliente" : "Editar Cliente");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titulo.setStyle("-fx-text-fill: #2c3e50;");
        titulo.setAlignment(Pos.CENTER);
        titulo.setMaxWidth(Double.MAX_VALUE);

        // Formulario
        VBox formulario = crearFormulario();

        // Botones
        HBox botones = crearBotones();

        root.getChildren().addAll(titulo, formulario, botones);

        Scene scene = new Scene(root, 450, 500);
        stage.setScene(scene);

        // Cargar datos si es edición
        if (!esNuevo) {
            cargarDatosCliente();
        }
    }

    /**
     * Crea el formulario de entrada de datos
     */
    private VBox crearFormulario() {
        VBox formulario = new VBox(10);
        formulario.setPadding(new Insets(20));
        formulario.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        // Campo Nombre
        Label lblNombre = new Label("Nombre Completo *");
        lblNombre.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo del cliente");

        // Campo Contacto
        Label lblContacto = new Label("Teléfono/Contacto *");
        lblContacto.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtContacto = new TextField();
        txtContacto.setPromptText("Número de teléfono o contacto");

        // Campo Tipo de Cliente
        Label lblTipoCliente = new Label("Tipo de Cliente *");
        lblTipoCliente.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        cbTipoCliente = new ComboBox<>();
        cbTipoCliente.getItems().addAll("Regular", "VIP", "Mayorista", "Empresarial", "Estudiante");
        cbTipoCliente.setValue("Regular");
        cbTipoCliente.setMaxWidth(Double.MAX_VALUE);

        // Campo Email
        Label lblEmail = new Label("Email");
        lblEmail.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtEmail = new TextField();
        txtEmail.setPromptText("correo@ejemplo.com");

        // Campo Dirección
        Label lblDireccion = new Label("Dirección");
        lblDireccion.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        txtDireccion = new TextArea();
        txtDireccion.setPromptText("Dirección completa del cliente");
        txtDireccion.setPrefRowCount(3);
        txtDireccion.setWrapText(true);

        // Información adicional si es edición
        if (!esNuevo) {
            VBox infoAdicional = new VBox(5);
            infoAdicional.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 10; -fx-background-radius: 3;");

            Label lblInfo = new Label("Información Adicional");
            lblInfo.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            lblInfo.setStyle("-fx-text-fill: #34495e;");

            Label lblId = new Label("ID: " + cliente.getId());
            Label lblFechaRegistro = new Label("Fecha de Registro: " + cliente.getFechaRegistro());
            Label lblTotalCompras = new Label(String.format("Total de Compras: $%.2f", cliente.getTotalCompras()));
            lblTotalCompras.setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71;");

            infoAdicional.getChildren().addAll(lblInfo, lblId, lblFechaRegistro, lblTotalCompras);
            formulario.getChildren().add(infoAdicional);
        }

        // Nota sobre campos obligatorios
        Label nota = new Label("* Campos obligatorios");
        nota.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 10px;");

        formulario.getChildren().addAll(
                lblNombre, txtNombre,
                lblContacto, txtContacto,
                lblTipoCliente, cbTipoCliente,
                lblEmail, txtEmail,
                lblDireccion, txtDireccion,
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
        btnGuardar.setOnAction(e -> guardarCliente());

        Button btnCancelar = new Button("❌ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancelar.setPrefWidth(100);
        btnCancelar.setOnAction(e -> stage.close());

        // Botón adicional para clientes existentes
        if (!esNuevo) {
            Button btnRestablecerDatos = new Button("🔄 Restablecer");
            btnRestablecerDatos.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
            btnRestablecerDatos.setPrefWidth(100);
            btnRestablecerDatos.setOnAction(e -> cargarDatosCliente());

            botones.getChildren().addAll(btnGuardar, btnRestablecerDatos, btnCancelar);
        } else {
            botones.getChildren().addAll(btnGuardar, btnCancelar);
        }

        return botones;
    }

    /**
     * Carga los datos del cliente en el formulario (para edición)
     */
    private void cargarDatosCliente() {
        txtNombre.setText(cliente.getNombre());
        txtContacto.setText(cliente.getContacto());
        cbTipoCliente.setValue(cliente.getTipoCliente());
        txtEmail.setText(cliente.getEmail());
        txtDireccion.setText(cliente.getDireccion());
    }

    /**
     * Guarda el cliente después de validar los datos
     */
    private void guardarCliente() {
        if (!validarDatos()) {
            return;
        }

        try {
            // Actualizar datos del cliente
            cliente.setNombre(txtNombre.getText().trim());
            cliente.setContacto(txtContacto.getText().trim());
            cliente.setTipoCliente(cbTipoCliente.getValue());
            cliente.setEmail(txtEmail.getText().trim());
            cliente.setDireccion(txtDireccion.getText().trim());

            // Guardar en el servicio
            boolean exito;
            if (esNuevo) {
                // Para clientes nuevos, el servicio genera el ID automáticamente
                Cliente clienteCreado = clienteService.crearCliente(
                        cliente.getNombre(),
                        cliente.getContacto(),
                        cliente.getTipoCliente());

                if (clienteCreado != null) {
                    clienteCreado.setEmail(cliente.getEmail());
                    clienteCreado.setDireccion(cliente.getDireccion());
                    exito = clienteService.actualizarCliente(clienteCreado);
                    this.cliente = clienteCreado; // Actualizar referencia
                } else {
                    exito = false;
                }
            } else {
                exito = clienteService.actualizarCliente(cliente);
            }

            if (exito) {
                guardado = true;
                mostrarInformacion("Éxito",
                        esNuevo ? "Cliente agregado correctamente." : "Cliente actualizado correctamente.");
                stage.close();
            } else {
                mostrarAlerta("Error", "No se pudo guardar el cliente.");
            }

        } catch (Exception e) {
            mostrarAlerta("Error inesperado", "Ocurrió un error al guardar el cliente: " + e.getMessage());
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
            errores.append("- El nombre es obligatorio\\n");
        } else if (txtNombre.getText().trim().length() < 2) {
            errores.append("- El nombre debe tener al menos 2 caracteres\\n");
        }

        // Validar contacto
        if (txtContacto.getText().trim().isEmpty()) {
            errores.append("- El contacto es obligatorio\\n");
        }

        // Validar tipo de cliente
        if (cbTipoCliente.getValue() == null) {
            errores.append("- Debe seleccionar un tipo de cliente\\n");
        }

        // Validar email si se proporciona
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !esEmailValido(email)) {
            errores.append("- El formato del email no es válido\\n");
        }

        // Verificar si ya existe un cliente con el mismo nombre (solo para nuevos)
        if (esNuevo) {
            boolean nombreExiste = clienteService.buscarClientesPorNombre(txtNombre.getText().trim())
                    .stream()
                    .anyMatch(c -> c.getNombre().equalsIgnoreCase(txtNombre.getText().trim()));

            if (nombreExiste) {
                errores.append("- Ya existe un cliente con ese nombre\\n");
            }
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
     * Muestra la ventana del formulario
     * 
     * @return true si se guardó el cliente, false si se canceló
     */
    public boolean mostrar() {
        stage.showAndWait();
        return guardado;
    }
}
