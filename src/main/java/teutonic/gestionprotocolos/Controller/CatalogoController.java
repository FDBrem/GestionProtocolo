package teutonic.gestionprotocolos.Controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import javafx.fxml.FXML;

import teutonic.gestionprotocolos.model.CatalogoItem;
import teutonic.gestionprotocolos.model.CatalogoTipo;
import teutonic.gestionprotocolos.repository.fake.FakeCatalogoRepository;
import teutonic.gestionprotocolos.service.CatalogoService;
import teutonic.gestionprotocolos.service.exception.CatalogoException;

import java.util.Optional;

public class CatalogoController {

    // Selector de catálogos
    @FXML
    private Button granjasButton;

    @FXML
    private Button sectoresButton;

    @FXML
    private Button clientesButton;

    // Búsqueda
    @FXML
    private TextField busquedaField;

    // Tabla
    @FXML
    private TableView<CatalogoItem> catalogoTable;

    @FXML
    private TableColumn<CatalogoItem, String> nombreColumn;

    @FXML
    private TableColumn<CatalogoItem, String> estadoColumn;

    @FXML
    private TableColumn<CatalogoItem, Void> accionesColumn;

    // Formulario
    @FXML
    private VBox formularioPanel;

    @FXML
    private Label formularioTituloLabel;

    @FXML
    private TextField nombreField;

    @FXML
    private CheckBox activoCheckBox;

    @FXML
    private Label mensajeFormularioLabel;

    @FXML
    private Button cancelarButton;

    @FXML
    private Button guardarButton;

    // Mensajes generales
    @FXML
    private Label mensajeGeneralLabel;

    @FXML
    private Button nuevoButton;

    // Servicio y datos
    private CatalogoService catalogoService;

    private final ObservableList<CatalogoItem> registros =
            FXCollections.observableArrayList();

    private CatalogoTipo catalogoActual = CatalogoTipo.GRANJA;

    // null significa que estamos creando un registro
    private CatalogoItem registroEditando;

    @FXML
    private void initialize() {

        FakeCatalogoRepository repository = new FakeCatalogoRepository();
        catalogoService = new CatalogoService(repository);

        configurarTabla();
        configurarEventos();
        configurarNavegacionTeclado();

        seleccionarCatalogo(CatalogoTipo.GRANJA);
    }

    // ==========================================
    // CONFIGURACIÓN DE TABLA
    // ==========================================

    private void configurarTabla() {

        catalogoTable.setItems(registros);

        nombreColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(
                        cellData.getValue().nombre()
                )
        );

        estadoColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(
                        cellData.getValue().activo()
                                ? "Activo"
                                : "Inactivo"
                )
        );

        configurarColumnaAcciones();

        catalogoTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    private void configurarColumnaAcciones() {

        accionesColumn.setCellFactory(
                new Callback<>() {

                    @Override
                    public TableCell<CatalogoItem, Void> call(
                            TableColumn<CatalogoItem, Void> column) {

                        return new TableCell<>() {

                            private final Button editarButton =
                                    new Button("Editar");

                            private final Button estadoButton =
                                    new Button();

                            private final HBox contenedor =
                                    new HBox(8, editarButton, estadoButton);

                            {
                                contenedor.setAlignment(Pos.CENTER_LEFT);

                                editarButton.getStyleClass()
                                        .add("catalogo-action-button");

                                estadoButton.getStyleClass()
                                        .add("catalogo-action-button");

                                editarButton.setOnAction(event -> {
                                    CatalogoItem registro = obtenerRegistroFila();

                                    if (registro != null) {
                                        mostrarFormularioEdicion(registro);
                                    }
                                });

                                estadoButton.setOnAction(event -> {
                                    CatalogoItem registro = obtenerRegistroFila();

                                    if (registro != null) {
                                        cambiarEstado(registro);
                                    }
                                });
                            }

                            private CatalogoItem obtenerRegistroFila() {

                                int indice = getIndex();

                                if (indice < 0
                                        || indice >= getTableView()
                                        .getItems().size()) {
                                    return null;
                                }

                                return getTableView()
                                        .getItems()
                                        .get(indice);
                            }

                            @Override
                            protected void updateItem(
                                    Void item,
                                    boolean empty) {

                                super.updateItem(item, empty);

                                if (empty || getIndex() < 0
                                        || getIndex() >= getTableView()
                                        .getItems().size()) {

                                    setGraphic(null);

                                } else {

                                    CatalogoItem registro =
                                            obtenerRegistroFila();

                                    estadoButton.setText(
                                            registro.activo()
                                                    ? "Desactivar"
                                                    : "Activar"
                                    );

                                    setGraphic(contenedor);
                                }
                            }
                        };
                    }
                }
        );
    }

    // ==========================================
    // EVENTOS
    // ==========================================

    private void configurarEventos() {

        granjasButton.setOnAction(event ->
                seleccionarCatalogo(CatalogoTipo.GRANJA)
        );

        sectoresButton.setOnAction(event ->
                seleccionarCatalogo(CatalogoTipo.SECTOR)
        );

        clientesButton.setOnAction(event ->
                seleccionarCatalogo(CatalogoTipo.CLIENTE)
        );

        busquedaField.textProperty().addListener(
                (observable, anterior, nuevo) ->
                        cargarRegistros(nuevo)
        );

        nuevoButton.setOnAction(event ->
                mostrarFormularioNuevo()
        );

        cancelarButton.setOnAction(event ->
                ocultarFormulario()
        );

        guardarButton.setOnAction(event ->
                guardarRegistro()
        );

        nombreField.setOnAction(event ->
                guardarRegistro()
        );
    }

    // ==========================================
    // NAVEGACIÓN POR TECLADO
    // ==========================================

    private void configurarNavegacionTeclado() {

        catalogoTable.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.INSERT) {

                mostrarFormularioNuevo();
                event.consume();

            } else if (event.getCode() == KeyCode.ENTER) {

                CatalogoItem seleccionado =
                        catalogoTable.getSelectionModel()
                                .getSelectedItem();

                if (seleccionado != null) {
                    mostrarFormularioEdicion(seleccionado);
                }

                event.consume();

            } else if (event.getCode() == KeyCode.ESCAPE) {

                ocultarFormulario();
                event.consume();
            }
        });

        busquedaField.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {

                busquedaField.clear();
                catalogoTable.requestFocus();
                event.consume();
            }
        });
    }

    // ==========================================
    // SELECCIÓN DE CATÁLOGO
    // ==========================================

    private void seleccionarCatalogo(CatalogoTipo tipo) {

        catalogoActual = tipo;

        ocultarFormulario();
        limpiarMensajes();

        busquedaField.clear();

        actualizarSelectorVisual(tipo);

        cargarRegistros("");
    }

    private void actualizarSelectorVisual(CatalogoTipo tipo) {

        granjasButton.getStyleClass()
                .remove("catalogo-tab-active");

        sectoresButton.getStyleClass()
                .remove("catalogo-tab-active");

        clientesButton.getStyleClass()
                .remove("catalogo-tab-active");

        switch (tipo) {

            case GRANJA ->
                    granjasButton.getStyleClass()
                            .add("catalogo-tab-active");

            case SECTOR ->
                    sectoresButton.getStyleClass()
                            .add("catalogo-tab-active");

            case CLIENTE ->
                    clientesButton.getStyleClass()
                            .add("catalogo-tab-active");
        }
    }

    // ==========================================
    // CARGA Y BÚSQUEDA
    // ==========================================

    private void cargarRegistros(String criterio) {

        registros.setAll(
                catalogoService.buscar(
                        catalogoActual,
                        criterio
                )
        );
    }

    // ==========================================
    // FORMULARIO: ALTA
    // ==========================================

    private void mostrarFormularioNuevo() {

        registroEditando = null;

        formularioTituloLabel.setText("Nuevo registro");

        nombreField.clear();

        activoCheckBox.setSelected(true);
        activoCheckBox.setDisable(true);

        mensajeFormularioLabel.setText("");

        mostrarFormulario();

        nombreField.requestFocus();
    }

    // ==========================================
    // FORMULARIO: EDICIÓN
    // ==========================================

    private void mostrarFormularioEdicion(CatalogoItem registro) {

        registroEditando = registro;

        formularioTituloLabel.setText("Editar registro");

        nombreField.setText(registro.nombre());

        activoCheckBox.setSelected(registro.activo());
        activoCheckBox.setDisable(false);

        mensajeFormularioLabel.setText("");

        mostrarFormulario();

        nombreField.requestFocus();
        nombreField.selectAll();
    }

    private void mostrarFormulario() {

        formularioPanel.setVisible(true);
        formularioPanel.setManaged(true);
    }

    private void ocultarFormulario() {

        formularioPanel.setVisible(false);
        formularioPanel.setManaged(false);

        registroEditando = null;
    }

    // ==========================================
    // GUARDAR: ALTA O EDICIÓN
    // ==========================================

    private void guardarRegistro() {

        String nombre = nombreField.getText();

        try {

            if (registroEditando == null) {

                // Alta
                catalogoService.crear(
                        catalogoActual,
                        nombre
                );

                mostrarMensajeGeneral(
                        "Registro creado correctamente.",
                        false
                );

            } else {

                // Edición
                catalogoService.actualizar(
                        catalogoActual,
                        registroEditando.id(),
                        nombre
                );

                // Actualizar estado si cambió
                if (registroEditando.activo()
                        != activoCheckBox.isSelected()) {

                    catalogoService.cambiarEstado(
                            catalogoActual,
                            registroEditando.id(),
                            activoCheckBox.isSelected()
                    );
                }

                mostrarMensajeGeneral(
                        "Registro actualizado correctamente.",
                        false
                );
            }

            ocultarFormulario();

            cargarRegistros(busquedaField.getText());

        } catch (CatalogoException exception) {

            mostrarMensajeFormulario(exception.getMessage());
        }
    }

    // ==========================================
    // ACTIVAR / DESACTIVAR
    // ==========================================

    private void cambiarEstado(CatalogoItem registro) {

        String accion = registro.activo()
                ? "desactivar"
                : "activar";

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Confirmar operación");
        confirmacion.setHeaderText("¿Deseás " + accion + " este registro?");
        confirmacion.setContentText(
                "Registro: " + registro.nombre()
        );

        Optional<ButtonType> resultado =
                confirmacion.showAndWait();

        if (resultado.isPresent()
                && resultado.get() == ButtonType.OK) {

            try {

                catalogoService.cambiarEstado(
                        catalogoActual,
                        registro.id(),
                        !registro.activo()
                );

                mostrarMensajeGeneral(
                        registro.activo()
                                ? "Registro desactivado correctamente."
                                : "Registro activado correctamente.",
                        false
                );

                cargarRegistros(busquedaField.getText());

            } catch (CatalogoException exception) {

                mostrarMensajeGeneral(
                        exception.getMessage(),
                        true
                );
            }
        }
    }

    // ==========================================
    // MENSAJES
    // ==========================================

    private void mostrarMensajeFormulario(String mensaje) {

        mensajeFormularioLabel.setText(mensaje);
        mensajeFormularioLabel.getStyleClass()
                .remove("catalogo-message-success");

        if (!mensajeFormularioLabel.getStyleClass()
                .contains("catalogo-message-error")) {

            mensajeFormularioLabel.getStyleClass()
                    .add("catalogo-message-error");
        }
    }

    private void mostrarMensajeGeneral(
            String mensaje,
            boolean error) {

        mensajeGeneralLabel.setText(mensaje);

        mensajeGeneralLabel.getStyleClass()
                .removeAll(
                        "catalogo-message-success",
                        "catalogo-message-error"
                );

        mensajeGeneralLabel.getStyleClass().add(
                error
                        ? "catalogo-message-error"
                        : "catalogo-message-success"
        );
    }

    private void limpiarMensajes() {

        mensajeGeneralLabel.setText("");
        mensajeFormularioLabel.setText("");

        mensajeGeneralLabel.getStyleClass()
                .removeAll(
                        "catalogo-message-success",
                        "catalogo-message-error"
                );

        mensajeFormularioLabel.getStyleClass()
                .removeAll(
                        "catalogo-message-success",
                        "catalogo-message-error"
                );
    }
}