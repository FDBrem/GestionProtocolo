
package teutonic.gestionprotocolos.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;

import teutonic.gestionprotocolos.model.PlantillaFormulario;
import teutonic.gestionprotocolos.service.PlantillaService;
import teutonic.gestionprotocolos.service.fake.PlantillaServiceFake;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

public class MainController {

    // =========================================================
    // SERVICIO
    // =========================================================

    private final PlantillaService plantillaService =
            new PlantillaServiceFake();

    // Datos temporales de números de muestra.
    // No representan números de protocolo.
    private static final Map<String, Integer> NUMEROS_MUESTRA = Map.of(
            "Pollo entero (hisopado)", 69,
            "CMS", 708,
            "Suprema", 6,
            "Partes de Trozado", 648,
            "Menudos de aves", 685,
            "Garras y Tronquitos", 685,
            "Piel de cogote", 58,
            "Harina de vísceras", 609,
            "Harina de plumas y sangre", 595
    );

    // =========================================================
    // GRIDS DE FORMULARIOS
    // =========================================================

    @FXML
    private GridPane productCardsGrid;

    @FXML
    private GridPane flourCardsGrid;

    @FXML
    private GridPane environmentalCardsGrid;

    // =========================================================
    // PANEL DERECHO
    // =========================================================

    @FXML
    private Label selectedFormTitle;

    @FXML
    private Label formDate;

    @FXML
    private Label formMethod;

    @FXML
    private Label formKit;

    @FXML
    private Label formWeight;

    @FXML
    private Label formSamplingPoint;

    @FXML
    private TextField formProtocol;

    @FXML
    private ComboBox<String> reviewedByCombo;

    @FXML
    private Label headerDate;

    @FXML
    private Label formNextSample;

    // =========================================================
    // NAVEGACIÓN
    // =========================================================

    @FXML
    private BorderPane mainRoot;

    @FXML
    private Button nuevoAnalisisButton;

    @FXML
    private Button catalogosButton;

    private Node pantallaInicio;
    private Node pantallaCatalogos;

    // =========================================================
    // ESTADO
    // =========================================================

    private AnalysisCardController tarjetaSeleccionada;

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // =========================================================
    // INICIALIZACIÓN
    // =========================================================

    @FXML
    public void initialize() {

        pantallaInicio = mainRoot.getCenter();

        inicializarEncabezado();

        cargarFormularios();

        plantillaService.buscarFormularioPorId(4)
                .ifPresent(this::actualizarPanel);
    }

    private void inicializarEncabezado() {

        // Fecha actual.
        actualizarFecha();

        // Número de protocolo demostrativo.
        formProtocol.setText("709");

        // Permitir solamente números.
        formProtocol.setTextFormatter(
                new TextFormatter<String>(change ->
                        change.getControlNewText().matches("\\d*")
                                ? change
                                : null
                )
        );

        // Responsables temporales.
        reviewedByCombo.getItems().setAll(
                "Responsable de laboratorio 1",
                "Responsable de laboratorio 2",
                "Responsable de laboratorio 3"
        );

        // No seleccionar automáticamente un responsable.
        reviewedByCombo.getSelectionModel().clearSelection();
    }

    // =========================================================
    // CARGA DE FORMULARIOS
    // =========================================================

    private void cargarFormularios() {

        List<PlantillaFormulario> formularios =
                plantillaService.listarFormularios();

        cargarPorFamilia(
                formularios,
                "PRODUCTO",
                productCardsGrid
        );

        cargarPorFamilia(
                formularios,
                "HARINA",
                flourCardsGrid
        );

        cargarPorFamilia(
                formularios,
                "AMBIENTAL",
                environmentalCardsGrid
        );
    }

    private void cargarPorFamilia(
            List<PlantillaFormulario> formularios,
            String familia,
            GridPane grid) {

        List<PlantillaFormulario> filtrados = formularios.stream()
                .filter(f -> familia.equals(f.familia()))
                .toList();

        for (int i = 0; i < filtrados.size(); i++) {

            agregarTarjeta(
                    filtrados.get(i),
                    grid,
                    i % 3,
                    i / 3
            );
        }
    }

    // =========================================================
    // CREACIÓN DE TARJETAS
    // =========================================================

    private void agregarTarjeta(
            PlantillaFormulario formulario,
            GridPane grid,
            int columna,
            int fila) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    MainController.class.getResource(
                            "/teutonic/gestionprotocolos/analysis-card.fxml"
                    )
            );

            Node card = loader.load();

            AnalysisCardController controller =
                    loader.getController();

            String determinaciones = formulario.analisis()
                    .stream()
                    .map(a -> a.analisis().nombre())
                    .reduce((a, b) -> a + " · " + b)
                    .orElse("Sin determinaciones");

            int numeroMuestra = NUMEROS_MUESTRA.getOrDefault(
                    formulario.nombre(),
                    0
            );

            controller.setData(
                    formulario.nombre(),
                    determinaciones,
                    numeroMuestra
            );

            controller.setOnClick(() -> {

                if (tarjetaSeleccionada != null) {
                    tarjetaSeleccionada.setSelected(false);
                }

                controller.setSelected(true);
                tarjetaSeleccionada = controller;

                actualizarPanel(formulario);
            });

            grid.add(card, columna, fila);

            // Selección visual inicial.
            if (formulario.idPlantilla() == 4) {
                controller.setSelected(true);
                tarjetaSeleccionada = controller;
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "No se pudo cargar la tarjeta: "
                            + formulario.nombre(),
                    e
            );
        }
    }

    // =========================================================
    // ACTUALIZACIÓN DEL PANEL DERECHO
    // =========================================================

    private void actualizarPanel(PlantillaFormulario formulario) {

        selectedFormTitle.setText(formulario.nombre());

        actualizarFecha();

        formMethod.setText(
                valorOAlternativo(formulario.metodoDefault())
        );

        formKit.setText(
                valorOAlternativo(formulario.equipoDefault())
        );

        formWeight.setText(formatearPeso(
                formulario.pesoMuestraG()
        ));

        // El punto de toma todavía no forma parte de PlantillaFormulario.
        formSamplingPoint.setText("Pendiente de definir");

        int numeroMuestra = NUMEROS_MUESTRA.getOrDefault(
                formulario.nombre(),
                0
        );

        formNextSample.setText(
                numeroMuestra > 0
                        ? String.valueOf(numeroMuestra)
                        : "-"
        );
    }
    private void actualizarFecha() {

        String fechaActual = LocalDate.now()
                .format(FORMATO_FECHA);

        headerDate.setText(fechaActual);
        formDate.setText(fechaActual + " (hoy)");
    }

    private String formatearPeso(Double peso) {

        if (peso == null) {
            return "No especificado";
        }

        NumberFormat formato =
                NumberFormat.getNumberInstance(
                        Locale.forLanguageTag("es-AR")
                );

        return formato.format(peso) + " g";
    }

    private String valorOAlternativo(String valor) {

        if (valor == null || valor.isBlank()) {
            return "No especificado";
        }

        return valor;
    }

    // =========================================================
    // NAVEGACIÓN ENTRE PANTALLAS
    // =========================================================

    @FXML
    private void mostrarCatalogos() {

        try {

            if (pantallaCatalogos == null) {

                FXMLLoader loader = new FXMLLoader(
                        MainController.class.getResource(
                                "/teutonic/gestionprotocolos/catalogo-view.fxml"
                        )
                );

                pantallaCatalogos = loader.load();
            }

            mainRoot.setCenter(pantallaCatalogos);

            actualizarBotonActivo(catalogosButton);

        } catch (IOException exception) {

            throw new RuntimeException(
                    "No se pudo cargar la pantalla de catálogos.",
                    exception
            );
        }
    }

    @FXML
    private void mostrarNuevoAnalisis() {

        mainRoot.setCenter(pantallaInicio);

        actualizarBotonActivo(nuevoAnalisisButton);
    }

    private void actualizarBotonActivo(Button botonActivo) {

        nuevoAnalisisButton.getStyleClass()
                .remove("sidebar-button-active");

        catalogosButton.getStyleClass()
                .remove("sidebar-button-active");

        if (!botonActivo.getStyleClass()
                .contains("sidebar-button-active")) {

            botonActivo.getStyleClass()
                    .add("sidebar-button-active");
        }
    }
}
