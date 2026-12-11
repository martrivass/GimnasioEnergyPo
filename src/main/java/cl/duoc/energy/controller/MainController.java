package cl.duoc.energy.controller;

import cl.duoc.energy.dao.PersistenciaException;
import cl.duoc.energy.model.*;
import cl.duoc.energy.repository.ServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    // Indicadores permanentes
    @FXML private Label lblTotalRegistrados;
    @FXML private Label lblSumaTotalCLP;
    @FXML private Label lblCuposActivos;

    // Búsqueda en tiempo real
    @FXML private TextField txtBuscar;

    // Tabla principal (RF2)
    @FXML private TableView<ServicioGimnasio> tblServicios;
    @FXML private TableColumn<ServicioGimnasio, String> colCodigo;
    @FXML private TableColumn<ServicioGimnasio, String> colTipo;
    @FXML private TableColumn<ServicioGimnasio, String> colDetalle;
    @FXML private TableColumn<ServicioGimnasio, String> colSocio;
    @FXML private TableColumn<ServicioGimnasio, String> colDuracion;
    @FXML private TableColumn<ServicioGimnasio, String> colJornada;
    @FXML private TableColumn<ServicioGimnasio, String> colEvaluacion;
    @FXML private TableColumn<ServicioGimnasio, String> colEstado;
    @FXML private TableColumn<ServicioGimnasio, String> colHoras;
    @FXML private TableColumn<ServicioGimnasio, String> colCosto;

    @FXML private TextArea txtResumen;

    private ServicioRepository repository;
    private final ObservableList<ServicioGimnasio> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<ServicioGimnasio> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoInscripcion()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoNombre()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDetalleEspecifico()));
        colSocio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSocio().toString()));
        colDuracion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDuracionMeses() + " meses"));
        colJornada.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getJornadaAcceso()));
        colEvaluacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isEvaluacionFisica() ? "Sí" : "No"));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colHoras.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().calcularHorasMensualesEstimadas() + " hrs/mes"));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%,d CLP", d.getValue().getCostoCalculado())));

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tblServicios.setItems(listaFiltrada);

        // Búsqueda en tiempo real por código o por dato del socio (RUT o nombre)
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltroTiempoReal(newVal));

        tblServicios.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, nuevoSel) -> {
            if (nuevoSel != null) {
                txtResumen.setText(nuevoSel.generarResumenPlan());
            }
        });
    }

    public void setRepository(ServicioRepository repository) {
        this.repository = repository;
        refrescarVista();
    }

    private void aplicarFiltroTiempoReal(String texto) {
        String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
        listaFiltrada.setPredicate(servicio -> {
            if (filtro.isEmpty()) {
                return true;
            }
            boolean coincideCodigo = servicio.getCodigoInscripcion().toLowerCase().contains(filtro);
            boolean coincideRut = servicio.getSocio().getRut().toLowerCase().contains(filtro);
            boolean coincideNombre = servicio.getSocio().getNombreCompleto().toLowerCase().contains(filtro);
            return coincideCodigo || coincideRut || coincideNombre;
        });
    }

