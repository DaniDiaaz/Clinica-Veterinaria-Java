package ui;
 
import excepciones.AnimalNoEncontradoException;
import excepciones.DatosInvalidosException;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import logica.ClinicaService;
import modelo.*;
 
import java.util.List;
import java.util.Optional;
 
/**
 * CLASE PRINCIPAL DE LA APLICACIÓN - JavaFX
 *
 * JavaFX funciona así:
 * 1. La clase extiende Application.
 * 2. El método start(Stage) es el equivalente al main() de la UI.
 * 3. Stage = la ventana principal.
 * 4. Scene = el contenido de la ventana.
 * 5. Los nodos (VBox, HBox, Button, etc.) son los componentes visuales.
 */
public class ClinicaApp extends Application {
 
    // Servicio con toda la lógica de negocio
    private ClinicaService servicio;
 
    // Listas observables: cuando cambian, la tabla se actualiza automáticamente
    private ObservableList<Animal> listaAnimalesUI;
    private ObservableList<Cita> listaCitasUI;
 
    // Tabla de animales (referencia global para poder refrescarla)
    private TableView<Animal> tablaAnimales;
    private TableView<Cita> tablaCitas;
 
    // Labels del panel de estadísticas
    private Label lblTotalAnimales;
    private Label lblTotalPerros;
    private Label lblTotalGatos;
    private Label lblTotalAves;
 
    /**
     * Punto de entrada de JavaFX. Se llama automáticamente al lanzar la app.
     */
    @Override
    public void start(Stage escenarioPrincipal) {
        servicio = new ClinicaService();
 
        // Inicializamos las listas observables con los datos cargados
        listaAnimalesUI = FXCollections.observableArrayList(servicio.getTodosLosAnimales());
        listaCitasUI    = FXCollections.observableArrayList(servicio.getTodasLasCitas());
 
        // Configuración de la ventana principal
        escenarioPrincipal.setTitle("🐾 Clínica Veterinaria San Roque");
        escenarioPrincipal.setMinWidth(900);
        escenarioPrincipal.setMinHeight(650);
 
        // Layout principal: TabPane (pestañas)
        TabPane pestanias = new TabPane();
        pestanias.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
 
        // Creamos las tres pestañas principales
        Tab tabInicio    = new Tab("🏠  Inicio",    crearPanelInicio());
        Tab tabAnimales  = new Tab("🐾  Animales",  crearPanelAnimales());
        Tab tabCitas     = new Tab("📅  Citas",     crearPanelCitas());
 
        pestanias.getTabs().addAll(tabInicio, tabAnimales, tabCitas);
 
        Scene escena = new Scene(pestanias, 950, 680);
        aplicarEstilos(escena);
 
        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.show();
    }
 
    // ==================== PANEL INICIO ====================
 
    /**
     * Panel de bienvenida con estadísticas rápidas.
     */
    private VBox crearPanelInicio() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(30));
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setStyle("-fx-background-color: #f0f4f8;");
 
        // Título
        Label titulo = new Label("Clínica Veterinaria San Roque");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titulo.setTextFill(Color.web("#2c3e50"));
 
        Label subtitulo = new Label("Sistema de gestión de pacientes");
        subtitulo.setFont(Font.font("Arial", 14));
        subtitulo.setTextFill(Color.web("#7f8c8d"));
 
        // Panel de estadísticas (HBox con 4 tarjetas)
        HBox tarjetas = new HBox(15);
        tarjetas.setAlignment(Pos.CENTER);
 
        lblTotalAnimales = new Label();
        lblTotalPerros   = new Label();
        lblTotalGatos    = new Label();
        lblTotalAves     = new Label();
 
        tarjetas.getChildren().addAll(
            crearTarjeta("🐾 Total Animales", lblTotalAnimales, "#3498db"),
            crearTarjeta("🐶 Perros",         lblTotalPerros,   "#e74c3c"),
            crearTarjeta("🐱 Gatos",          lblTotalGatos,    "#9b59b6"),
            crearTarjeta("🐦 Aves",           lblTotalAves,     "#27ae60")
        );
 
        actualizarEstadisticas();
 
        // Información del sistema
        Label infoLabel = new Label("Usa las pestañas superiores para gestionar animales y citas.");
        infoLabel.setFont(Font.font("Arial", 13));
        infoLabel.setTextFill(Color.web("#95a5a6"));
 
        panel.getChildren().addAll(titulo, subtitulo, new Separator(), tarjetas, infoLabel);
        return panel;
    }
 
    /**
     * Crea una tarjeta visual para las estadísticas.
     */
    private VBox crearTarjeta(String titulo, Label lblNumero, String color) {
        VBox tarjeta = new VBox(8);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setPadding(new Insets(20));
        tarjeta.setPrefWidth(160);
        tarjeta.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
 
        Label lblTitulo = new Label(titulo);
        lblTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        lblTitulo.setTextFill(Color.WHITE);
 
        lblNumero.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        lblNumero.setTextFill(Color.WHITE);
 
        tarjeta.getChildren().addAll(lblTitulo, lblNumero);
        return tarjeta;
    }
 
    // ==================== PANEL ANIMALES ====================
 
    /**
     * Panel completo de gestión de animales.
     * Contiene: barra de búsqueda + tabla + botones de acción + formulario.
     */
    private BorderPane crearPanelAnimales() {
        BorderPane panel = new BorderPane();
        panel.setPadding(new Insets(15));
 
        // ---- ARRIBA: barra de búsqueda ----
        HBox barraBusqueda = new HBox(10);
        barraBusqueda.setAlignment(Pos.CENTER_LEFT);
        barraBusqueda.setPadding(new Insets(0, 0, 10, 0));
 
        TextField campoBusqueda = new TextField();
        campoBusqueda.setPromptText("Buscar por nombre o dueño...");
        campoBusqueda.setPrefWidth(250);
 
        Button btnBuscar = new Button("🔍 Buscar");
        Button btnMostrarTodos = new Button("↺ Todos");
 
        btnBuscar.setOnAction(e -> {
            List<Animal> resultado = servicio.buscarPorNombre(campoBusqueda.getText());
            listaAnimalesUI.setAll(resultado);
        });
 
        btnMostrarTodos.setOnAction(e -> {
            campoBusqueda.clear();
            listaAnimalesUI.setAll(servicio.getTodosLosAnimales());
        });
 
        barraBusqueda.getChildren().addAll(new Label("Buscar:"), campoBusqueda, btnBuscar, btnMostrarTodos);
 
        // ---- CENTRO: tabla de animales ----
        tablaAnimales = crearTablaAnimales();
 
        // ---- ABAJO: botones ----
        HBox botones = new HBox(10);
        botones.setPadding(new Insets(10, 0, 0, 0));
        botones.setAlignment(Pos.CENTER_LEFT);
 
        Button btnAddPerro = new Button("➕ Añadir Perro");
        Button btnAddGato  = new Button("➕ Añadir Gato");
        Button btnAddAve   = new Button("➕ Añadir Ave");
        Button btnEliminar = new Button("🗑 Eliminar");
        Button btnSonido   = new Button("🔊 Sonido");
 
        // Estilos visuales
        btnAddPerro.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAddGato.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAddAve.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSonido.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
 
        // Acciones de los botones
        btnAddPerro.setOnAction(e -> mostrarDialogoAddPerro());
        btnAddGato.setOnAction(e -> mostrarDialogoAddGato());
        btnAddAve.setOnAction(e -> mostrarDialogoAddAve());
        btnEliminar.setOnAction(e -> eliminarAnimalSeleccionado());
        btnSonido.setOnAction(e -> reproducirSonidoAnimal());
 
        botones.getChildren().addAll(btnAddPerro, btnAddGato, btnAddAve, btnEliminar, btnSonido);
 
        panel.setTop(barraBusqueda);
        panel.setCenter(tablaAnimales);
        panel.setBottom(botones);
 
        return panel;
    }
 
    /**
     * Crea y configura la tabla de animales con sus columnas.
     * TableView en JavaFX: cada columna se vincula a un getter del objeto.
     */
    @SuppressWarnings("unchecked")
    private TableView<Animal> crearTablaAnimales() {
        TableView<Animal> tabla = new TableView<>();
        tabla.setItems(listaAnimalesUI);
        tabla.setPlaceholder(new Label("No hay animales registrados. ¡Añade el primero!"));
 
        // PropertyValueFactory enlaza la columna con el getter del objeto.
        // "nombre" → llama al método getNombre() automáticamente.
        TableColumn<Animal, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);
 
        TableColumn<Animal, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoAnimal"));
        colTipo.setPrefWidth(80);
 
        TableColumn<Animal, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(120);
 
        TableColumn<Animal, Integer> colEdad = new TableColumn<>("Edad");
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colEdad.setPrefWidth(60);
 
        TableColumn<Animal, String> colDuenio = new TableColumn<>("Dueño/a");
        colDuenio.setCellValueFactory(new PropertyValueFactory<>("nombreDuenio"));
        colDuenio.setPrefWidth(140);
 
        TableColumn<Animal, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefonoDuenio"));
        colTelefono.setPrefWidth(110);
 
        // Columna calculada: usamos lambda para obtener el dato extra de cada subclase
        TableColumn<Animal, String> colExtra = new TableColumn<>("Info Extra");
        colExtra.setCellValueFactory(data -> {
            Animal a = data.getValue();
            if (a instanceof Perro) return new SimpleStringProperty("Raza: " + ((Perro)a).getRaza());
            if (a instanceof Gato)  return new SimpleStringProperty(((Gato)a).isEsDeInterior() ? "Interior" : "Exterior");
            if (a instanceof Ave)   return new SimpleStringProperty("Especie: " + ((Ave)a).getEspecie());
            return new SimpleStringProperty("-");
        });
        colExtra.setPrefWidth(150);
 
        tabla.getColumns().addAll(colId, colTipo, colNombre, colEdad, colDuenio, colTelefono, colExtra);
        return tabla;
    }
 
    // ==================== PANEL CITAS ====================
 
    private BorderPane crearPanelCitas() {
        BorderPane panel = new BorderPane();
        panel.setPadding(new Insets(15));
 
        tablaCitas = crearTablaCitas();
 
        HBox botones = new HBox(10);
        botones.setPadding(new Insets(10, 0, 0, 0));
 
        Button btnAddCita  = new Button("📅 Nueva Cita");
        Button btnEliminar = new Button("🗑 Eliminar Cita");
 
        btnAddCita.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
 
        btnAddCita.setOnAction(e -> mostrarDialogoAddCita());
        btnEliminar.setOnAction(e -> eliminarCitaSeleccionada());
 
        botones.getChildren().addAll(btnAddCita, btnEliminar);
 
        panel.setCenter(tablaCitas);
        panel.setBottom(botones);
        return panel;
    }
 
    @SuppressWarnings("unchecked")
    private TableView<Cita> crearTablaCitas() {
        TableView<Cita> tabla = new TableView<>();
        tabla.setItems(listaCitasUI);
        tabla.setPlaceholder(new Label("No hay citas programadas."));
 
        TableColumn<Cita, Integer> colId     = new TableColumn<>("ID Cita");
        colId.setCellValueFactory(new PropertyValueFactory<>("idCita"));
        colId.setPrefWidth(70);
 
        TableColumn<Cita, String> colAnimal  = new TableColumn<>("Animal");
        colAnimal.setCellValueFactory(new PropertyValueFactory<>("nombreAnimal"));
        colAnimal.setPrefWidth(120);
 
        TableColumn<Cita, String> colFecha   = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colFecha.setPrefWidth(100);
 
        TableColumn<Cita, String> colHora    = new TableColumn<>("Hora");
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        colHora.setPrefWidth(70);
 
        TableColumn<Cita, String> colMotivo  = new TableColumn<>("Motivo");
        colMotivo.setCellValueFactory(new PropertyValueFactory<>("motivo"));
        colMotivo.setPrefWidth(180);
 
        TableColumn<Cita, String> colVet     = new TableColumn<>("Veterinario/a");
        colVet.setCellValueFactory(new PropertyValueFactory<>("veterinario"));
        colVet.setPrefWidth(150);
 
        tabla.getColumns().addAll(colId, colAnimal, colFecha, colHora, colMotivo, colVet);
        return tabla;
    }
 
    // ==================== DIÁLOGOS (FORMULARIOS EMERGENTES) ====================
 
    /**
     * Diálogo para añadir un perro.
     * Dialog<ButtonType> crea una ventana emergente con botones OK/Cancelar.
     */
    private void mostrarDialogoAddPerro() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Añadir Perro");
        dialogo.setHeaderText("Introduce los datos del perro:");
 
        // Campos del formulario
        TextField txtNombre   = new TextField(); txtNombre.setPromptText("Nombre del perro");
        TextField txtEdad     = new TextField(); txtEdad.setPromptText("Edad (años)");
        TextField txtDuenio   = new TextField(); txtDuenio.setPromptText("Nombre del dueño");
        TextField txtTelefono = new TextField(); txtTelefono.setPromptText("Teléfono");
        TextField txtRaza     = new TextField(); txtRaza.setPromptText("Raza");
 
        // Grid para organizar los campos
        GridPane grid = crearGrid(
            new String[]{"Nombre:", "Edad:", "Dueño/a:", "Teléfono:", "Raza:"},
            new TextField[]{txtNombre, txtEdad, txtDuenio, txtTelefono, txtRaza}
        );
 
        dialogo.getDialogPane().setContent(grid);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogo.getDialogPane().setPrefWidth(350);
 
        Optional<ButtonType> resultado = dialogo.showAndWait();
 
        // Solo procesamos si el usuario pulsó OK
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                int edad = Integer.parseInt(txtEdad.getText().trim());
                servicio.agregarPerro(txtNombre.getText(), edad, txtDuenio.getText(), txtTelefono.getText(), txtRaza.getText());
                refrescarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "¡Éxito!", "Perro añadido correctamente.");
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "La edad debe ser un número entero.");
            } catch (DatosInvalidosException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Datos inválidos", ex.getMessage());
            }
        }
    }
 
    private void mostrarDialogoAddGato() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Añadir Gato");
        dialogo.setHeaderText("Introduce los datos del gato:");
 
        TextField txtNombre   = new TextField(); txtNombre.setPromptText("Nombre del gato");
        TextField txtEdad     = new TextField(); txtEdad.setPromptText("Edad (años)");
        TextField txtDuenio   = new TextField(); txtDuenio.setPromptText("Nombre del dueño");
        TextField txtTelefono = new TextField(); txtTelefono.setPromptText("Teléfono");
        CheckBox  chkInterior = new CheckBox("¿Es de interior?");
 
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Nombre:"), txtNombre);
        grid.addRow(1, new Label("Edad:"),   txtEdad);
        grid.addRow(2, new Label("Dueño/a:"), txtDuenio);
        grid.addRow(3, new Label("Teléfono:"), txtTelefono);
        grid.addRow(4, chkInterior);
 
        dialogo.getDialogPane().setContent(grid);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
 
        Optional<ButtonType> resultado = dialogo.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                int edad = Integer.parseInt(txtEdad.getText().trim());
                servicio.agregarGato(txtNombre.getText(), edad, txtDuenio.getText(), txtTelefono.getText(), chkInterior.isSelected());
                refrescarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "¡Éxito!", "Gato añadido correctamente.");
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "La edad debe ser un número entero.");
            } catch (DatosInvalidosException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Datos inválidos", ex.getMessage());
            }
        }
    }
 
    private void mostrarDialogoAddAve() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Añadir Ave");
        dialogo.setHeaderText("Introduce los datos del ave:");
 
        TextField txtNombre   = new TextField(); txtNombre.setPromptText("Nombre del ave");
        TextField txtEdad     = new TextField(); txtEdad.setPromptText("Edad (años)");
        TextField txtDuenio   = new TextField(); txtDuenio.setPromptText("Nombre del dueño");
        TextField txtTelefono = new TextField(); txtTelefono.setPromptText("Teléfono");
        TextField txtEspecie  = new TextField(); txtEspecie.setPromptText("Especie (Loro, Canario...)");
 
        GridPane grid = crearGrid(
            new String[]{"Nombre:", "Edad:", "Dueño/a:", "Teléfono:", "Especie:"},
            new TextField[]{txtNombre, txtEdad, txtDuenio, txtTelefono, txtEspecie}
        );
 
        dialogo.getDialogPane().setContent(grid);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
 
        Optional<ButtonType> resultado = dialogo.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                int edad = Integer.parseInt(txtEdad.getText().trim());
                servicio.agregarAve(txtNombre.getText(), edad, txtDuenio.getText(), txtTelefono.getText(), txtEspecie.getText());
                refrescarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "¡Éxito!", "Ave añadida correctamente.");
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "La edad debe ser un número entero.");
            } catch (DatosInvalidosException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Datos inválidos", ex.getMessage());
            }
        }
    }
 
    private void mostrarDialogoAddCita() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nueva Cita");
        dialogo.setHeaderText("Introduce los datos de la cita:");
 
        TextField txtIdAnimal   = new TextField(); txtIdAnimal.setPromptText("ID del animal");
        TextField txtFecha      = new TextField(); txtFecha.setPromptText("DD/MM/YYYY");
        TextField txtHora       = new TextField(); txtHora.setPromptText("HH:MM");
        TextField txtMotivo     = new TextField(); txtMotivo.setPromptText("Revisión, Vacuna, Cirugía...");
        TextField txtVeterinario= new TextField(); txtVeterinario.setPromptText("Nombre del veterinario");
 
        GridPane grid = crearGrid(
            new String[]{"ID Animal:", "Fecha:", "Hora:", "Motivo:", "Veterinario/a:"},
            new TextField[]{txtIdAnimal, txtFecha, txtHora, txtMotivo, txtVeterinario}
        );
 
        dialogo.getDialogPane().setContent(grid);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
 
        Optional<ButtonType> resultado = dialogo.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                int idAnimal = Integer.parseInt(txtIdAnimal.getText().trim());
                servicio.agregarCita(idAnimal, txtFecha.getText(), txtHora.getText(), txtMotivo.getText(), txtVeterinario.getText());
                refrescarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "¡Éxito!", "Cita registrada correctamente.");
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "El ID del animal debe ser un número.");
            } catch (AnimalNoEncontradoException | DatosInvalidosException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        }
    }
 
    // ==================== ACCIONES ====================
 
    private void eliminarAnimalSeleccionado() {
        Animal seleccionado = tablaAnimales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un animal de la tabla primero.");
            return;
        }
 
        // Confirmación antes de eliminar
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setContentText("¿Seguro que quieres eliminar a " + seleccionado.getNombre() + "? También se eliminarán sus citas.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
 
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                servicio.eliminarAnimal(seleccionado.getId());
                refrescarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", seleccionado.getNombre() + " eliminado correctamente.");
            } catch (AnimalNoEncontradoException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        }
    }
 
    private void eliminarCitaSeleccionada() {
        Cita seleccionada = tablaCitas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona una cita de la tabla primero.");
            return;
        }
        servicio.eliminarCita(seleccionada.getIdCita());
        refrescarDatos();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminada", "Cita eliminada correctamente.");
    }
 
    /**
     * Polimorfismo en acción: llamamos a hacerSonido() sin saber el tipo exacto.
     * Java sabe en tiempo de ejecución si es Perro, Gato o Ave y llama al método correcto.
     */
    private void reproducirSonidoAnimal() {
        Animal seleccionado = tablaAnimales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un animal primero.");
            return;
        }
        // ¡Polimorfismo! No necesitamos hacer if/else para cada tipo de animal
        mostrarAlerta(Alert.AlertType.INFORMATION,
            seleccionado.getNombre() + " dice:",
            seleccionado.hacerSonido()); // Cada animal tiene su implementación
    }
 
    // ==================== UTILIDADES ====================
 
    /**
     * Refresca las tablas y estadísticas con los datos actuales del servicio.
     */
    private void refrescarDatos() {
        listaAnimalesUI.setAll(servicio.getTodosLosAnimales());
        listaCitasUI.setAll(servicio.getTodasLasCitas());
        actualizarEstadisticas();
    }
 
    private void actualizarEstadisticas() {
        lblTotalAnimales.setText(String.valueOf(servicio.getTotalAnimales()));
        lblTotalPerros.setText(String.valueOf(servicio.getTotalPerros()));
        lblTotalGatos.setText(String.valueOf(servicio.getTotalGatos()));
        lblTotalAves.setText(String.valueOf(servicio.getTotalAves()));
    }
 
    /**
     * Crea un GridPane con pares etiqueta-campo de forma genérica.
     */
    private GridPane crearGrid(String[] etiquetas, TextField[] campos) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        for (int i = 0; i < etiquetas.length; i++) {
            grid.addRow(i, new Label(etiquetas[i]), campos[i]);
        }
        return grid;
    }
 
    /**
     * Muestra un cuadro de diálogo de alerta reutilizable.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
 
    /**
     * Aplica estilos CSS básicos a toda la aplicación.
     */
    private void aplicarEstilos(Scene escena) {
        escena.getRoot().setStyle(
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;" +
            "-fx-font-size: 13px;"
        );
    }
 
    /**
     * MÉTODO MAIN - Punto de entrada del programa.
     * En JavaFX llamamos a launch() que internamente llama a start().
     */
    public static void main(String[] args) {
        launch(args);
    }
}